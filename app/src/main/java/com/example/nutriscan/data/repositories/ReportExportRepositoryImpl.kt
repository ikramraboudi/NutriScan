package com.example.nutriscan.data.repositories

import android.app.Application
import android.content.ContentValues
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.nutriscan.R
import com.example.nutriscan.data.repositories.models.NutritionReportExportData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Génère un rapport PDF A4 natif via android.graphics.pdf.PdfDocument dans cacheDir/exports/
 * et retourne son URI FileProvider prête au partage ou à la visualisation.
 */
class ReportExportRepositoryImpl @Inject constructor(
    private val application: Application
) : ReportExportRepository {

    /** Crée le PDF A4 dans cacheDir/exports et retourne son URI FileProvider partageable. */
    override suspend fun exportNutritionReportPdf(reportData: NutritionReportExportData): String =
        withContext(Dispatchers.IO) {
            val localizedRes = createLocalizedResources(reportData.languageCode)
            val exportsDir = File(application.cacheDir, EXPORTS_DIR).apply { mkdirs() }
            val periodSlug = if (reportData.isWeekly) "week" else "day"
            val fileTimestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val pdfFile = File(exportsDir, "nutriscan_report_${periodSlug}_$fileTimestamp.pdf")

            val document = PdfDocument()
            try {
                PdfWriter(document, localizedRes, reportData).render()
                FileOutputStream(pdfFile).use { out ->
                    document.writeTo(out)
                }
            } finally {
                document.close()
            }

            FileProvider.getUriForFile(
                application,
                "${application.packageName}.fileprovider",
                pdfFile
            ).toString()
        }

    /** Enregistre le PDF dans le dossier public Téléchargements/NutriScan et retourne son nom. */
    override suspend fun savePdfToDownloads(sourceUri: String): String =
        withContext(Dispatchers.IO) {
            val parsedUri = Uri.parse(sourceUri)
            val resolver = application.contentResolver
            val queriedName = runCatching {
                resolver.query(parsedUri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (idx >= 0) cursor.getString(idx) else null
                        } else {
                            null
                        }
                    }
            }.getOrNull()
            val fileName = resolvePdfFileName(
                uriString = sourceUri,
                queriedDisplayName = queriedName
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/NutriScan")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val targetUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IOException("Unable to create PDF in Downloads")
                try {
                    copyUriContentToStream(parsedUri) { input ->
                        resolver.openOutputStream(targetUri)?.use { output ->
                            input.copyTo(output)
                        } ?: throw IOException("Unable to open Downloads output stream")
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(targetUri, values, null, null)
                } catch (e: Exception) {
                    resolver.delete(targetUri, null, null)
                    throw e
                }
            } else {
                val publicDownloads = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "NutriScan"
                )
                val targetDir = if (publicDownloads.exists() || publicDownloads.mkdirs()) {
                    publicDownloads
                } else {
                    File(application.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "NutriScan")
                        .apply { mkdirs() }
                }
                val destFile = File(targetDir, fileName)
                try {
                    copyUriContentToStream(parsedUri) { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                } catch (_: SecurityException) {
                    val appDownloads = File(
                        application.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                        "NutriScan"
                    ).apply { mkdirs() }
                    val fallbackFile = File(appDownloads, fileName)
                    copyUriContentToStream(parsedUri) { input ->
                        FileOutputStream(fallbackFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    MediaScannerConnection.scanFile(
                        application,
                        arrayOf(fallbackFile.absolutePath),
                        arrayOf("application/pdf"),
                        null
                    )
                    return@withContext fallbackFile.name
                }
                MediaScannerConnection.scanFile(
                    application,
                    arrayOf(destFile.absolutePath),
                    arrayOf("application/pdf"),
                    null
                )
            }

            fileName
        }

    /** Copie le flux binaire d'un URI source vers la destination fournie. */
    private fun copyUriContentToStream(sourceUri: Uri, writer: (java.io.InputStream) -> Unit) {
        application.contentResolver.openInputStream(sourceUri)?.use(writer)
            ?: throw IOException("Source PDF file not found")
    }

    /** Crée un objet Resources configuré dans la langue choisie du profil. */
    private fun createLocalizedResources(languageCode: String): Resources {
        val locale = Locale(languageCode.ifBlank { "fr" })
        val config = Configuration(application.resources.configuration).apply {
            setLocale(locale)
        }
        return application.createConfigurationContext(config).resources
    }

    private class PdfWriter(
        private val document: PdfDocument,
        private val res: Resources,
        private val data: NutritionReportExportData
    ) {
        private val pageWidth = 595
        private val pageHeight = 842
        private val margin = 32f
        private val contentWidth = pageWidth - 2 * margin

        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var y = 0f

        private val emerald = Color.rgb(13, 154, 99)
        private val darkEmerald = Color.rgb(11, 122, 79)
        private val softMint = Color.rgb(236, 253, 245)
        private val inkDark = Color.rgb(16, 35, 27)
        private val inkMuted = Color.rgb(95, 110, 103)
        private val cardStroke = Color.rgb(220, 232, 226)
        private val cardBg = Color.rgb(248, 250, 249)

        /** Orchestre le dessin complet de toutes les sections du rapport PDF. */
        fun render() {
            startNewPage()
            drawHeaderBanner()
            drawValidationBanner()
            drawKpiSummaryGrid()
            drawActivitySection()
            if (data.isWeekly && data.dailyBreakdown.isNotEmpty()) {
                drawWeeklyBreakdownTable()
            }
            drawMealsTable()
            drawAdviceSection()
            drawPageFooter()
            finishCurrentPage()
        }

        /** Ouvre une nouvelle page A4 et réinitialise le curseur vertical y. */
        private fun startNewPage() {
            finishCurrentPage()
            pageNumber++
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            currentPage = document.startPage(info)
            canvas = currentPage?.canvas
            y = margin
        }

        /** Finalise la page PDF en cours dans le document. */
        private fun finishCurrentPage() {
            currentPage?.let { document.finishPage(it) }
            currentPage = null
            canvas = null
        }

        /** Déclenche un saut de page si l'espace restant est insuffisant. */
        private fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - 44f) {
                drawPageFooter()
                startNewPage()
            }
        }

        /** Dessine la bannière supérieure avec nom utilisateur, période et date. */
        private fun drawHeaderBanner() {
            val c = canvas ?: return
            val bannerHeight = 86f
            val rect = RectF(margin, y, pageWidth - margin, y + bannerHeight)
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald }
            c.drawRoundRect(rect, 14f, 14f, bgPaint)

            val logoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(235, 255, 255, 255)
                textSize = 11.5f
            }

            val periodTitle = res.getString(
                if (data.isWeekly) R.string.pdf_period_weekly else R.string.pdf_period_daily
            )
            c.drawText("NutriScan  •  $periodTitle", margin + 18f, y + 32f, logoPaint)

            val userLabel = if (data.username.isNotBlank()) {
                "${data.userFullName} (@${data.username})"
            } else {
                data.userFullName
            }
            c.drawText("$userLabel   |   ${data.periodLabel}", margin + 18f, y + 54f, subPaint)

            val generatedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            c.drawText(
                res.getString(R.string.pdf_generated_at, generatedAt),
                margin + 18f,
                y + 72f,
                subPaint
            )

            y += bannerHeight + 16f
        }

        /** Dessine l'encart coloré de validation (zone 85-115 %) et la série streak. */
        private fun drawValidationBanner() {
            ensureSpace(64f)
            val c = canvas ?: return
            val (bgColor, accentColor, labelRes) = when (data.validationStatusCode) {
                "GOAL_MET" -> Triple(softMint, darkEmerald, R.string.pdf_validation_met)
                "EXCEEDED" -> Triple(Color.rgb(253, 236, 236), Color.rgb(220, 38, 38), R.string.pdf_validation_exceeded)
                else -> Triple(Color.rgb(254, 243, 199), Color.rgb(180, 105, 9), R.string.pdf_validation_insufficient)
            }

            val rect = RectF(margin, y, pageWidth - margin, y + 52f)
            c.drawRoundRect(rect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
            c.drawRoundRect(
                rect,
                10f,
                10f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.2f
                    color = accentColor
                }
            )

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                textSize = 10.5f
            }

            c.drawText(
                "${res.getString(R.string.pdf_validation_header)} : ${res.getString(labelRes)} (${data.validationPercentage}%)",
                margin + 14f,
                y + 22f,
                titlePaint
            )
            c.drawText(
                "${data.consumedCalories} / ${data.goalCalories} kcal   •   ${res.getString(R.string.metric_streak)}: ${data.streakDays} d",
                margin + 14f,
                y + 40f,
                subPaint
            )

            y += 66f
        }

        /** Dessine la grille de 4 cartes KPI (Calories, Protéines, Glucides, Hydratation). */
        private fun drawKpiSummaryGrid() {
            ensureSpace(84f)
            val c = canvas ?: return
            val boxGap = 10f
            val boxW = (contentWidth - boxGap * 3) / 4f
            val boxH = 68f

            val cards = listOf(
                Triple(res.getString(R.string.daily_calories), "${data.consumedCalories} kcal", "/ ${data.goalCalories}"),
                Triple(res.getString(R.string.protein), "${data.proteinsGrams} g", "/ ${data.goalProteins} g"),
                Triple(res.getString(R.string.carbs), "${data.carbsGrams} g", "/ ${data.goalCarbs} g"),
                Triple(res.getString(R.string.hydration_title), "${data.waterMl} ml", "/ ${data.waterGoalMl} ml")
            )

            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkMuted
                textSize = 9.5f
            }
            val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emerald
                textSize = 9.5f
            }

            cards.forEachIndexed { idx, (title, value, sub) ->
                val left = margin + idx * (boxW + boxGap)
                val rect = RectF(left, y, left + boxW, y + boxH)
                c.drawRoundRect(rect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg })
                c.drawRoundRect(
                    rect,
                    10f,
                    10f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 1f
                        color = cardStroke
                    }
                )
                c.drawText(title.take(18), left + 10f, y + 18f, labelPaint)
                c.drawText(value, left + 10f, y + 40f, valPaint)
                c.drawText(sub, left + 10f, y + 56f, subPaint)
            }

            y += boxH + 16f
        }

        /** Dessine le bloc niveau d'activité, TDEE et conseil associé. */
        private fun drawActivitySection() {
            ensureSpace(58f)
            drawSectionTitle(res.getString(R.string.activity_stats_title))

            val activityLabel = res.getString(
                when (data.activityLevelCode.uppercase()) {
                    "SEDENTARY" -> R.string.activity_sedentary
                    "LIGHT" -> R.string.activity_light
                    "VERY_ACTIVE" -> R.string.activity_very_active
                    "EXTRA_ACTIVE" -> R.string.activity_extra_active
                    else -> R.string.activity_moderate
                }
            )
            val adviceText = res.getString(
                when (data.activityAdviceCode) {
                    "PRACTICE_SPORT" -> R.string.activity_advice_practice_sport
                    "WALK_MORE" -> R.string.activity_advice_walk_more
                    "MODERATE_BOOST" -> R.string.activity_advice_moderate_boost
                    "EXCELLENT_MOMENTUM" -> R.string.activity_advice_excellent
                    else -> R.string.activity_advice_keep_pace
                }
            )

            val summaryLine = "$activityLabel  •  TDEE: ${data.estimatedTdee} kcal/d  •  ${res.getString(R.string.fat)}: ${data.fatGrams}/${data.goalFat} g"
            drawWrappedText(summaryLine, inkDark, 10.5f, bold = true)
            drawWrappedText(adviceText, darkEmerald, 10.5f, bold = false)
            y += 10f
        }

        /** Dessine le récapitulatif jour par jour sur 7 jours (rapport hebdo). */
        private fun drawWeeklyBreakdownTable() {
            ensureSpace(64f)
            drawSectionTitle(res.getString(R.string.weekly_intake_title))

            val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                textSize = 10f
            }
            val checkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emerald
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            data.dailyBreakdown.forEach { day ->
                ensureSpace(20f)
                val line = "${day.date} (${day.dayLabel})  —  ${day.calories} kcal   |   P:${day.proteins}g  G:${day.carbs}g  L:${day.fat}g"
                canvas?.drawText(line, margin + 8f, y + 12f, rowPaint)
                val statusStr = if (day.isGoalMet) "✓ ${res.getString(R.string.tip_status_good)}" else "•"
                canvas?.drawText(statusStr, pageWidth - margin - 80f, y + 12f, if (day.isGoalMet) checkPaint else rowPaint)
                y += 18f
            }
            y += 10f
        }

        /** Dessine la liste détaillée des repas consommés sur la période. */
        private fun drawMealsTable() {
            ensureSpace(50f)
            drawSectionTitle(res.getString(R.string.today_meals_title))

            val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                textSize = 10f
            }
            if (data.meals.isEmpty()) {
                drawWrappedText(res.getString(R.string.no_meals_today), inkMuted, 10.5f, bold = false)
                y += 8f
                return
            }

            data.meals.take(28).forEach { meal ->
                ensureSpace(22f)
                val nameShort = meal.foodName.take(28)
                val line = "${meal.date}  •  $nameShort (${meal.grams}g)  —  ${meal.calories} kcal  [P:${meal.proteins}g G:${meal.carbs}g L:${meal.fat}g]"
                canvas?.drawText(line, margin + 8f, y + 12f, rowPaint)
                y += 17f
            }
            y += 10f
        }

        /** Dessine la section des conseils nutritionnels personnalisés. */
        private fun drawAdviceSection() {
            if (data.recommendations.isEmpty()) return
            ensureSpace(50f)
            drawSectionTitle(res.getString(R.string.daily_tips_title))

            data.recommendations.forEach { rec ->
                ensureSpace(44f)
                drawWrappedText("• ${rec.title}", darkEmerald, 10.5f, bold = true)
                drawWrappedText("  ${rec.description}", inkMuted, 9.8f, bold = false)
                y += 4f
            }
        }

        /** Dessine un titre de section souligné dans le PDF. */
        private fun drawSectionTitle(title: String) {
            ensureSpace(26f)
            val c = canvas ?: return
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emerald
                textSize = 12.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText(title, margin, y + 14f, paint)
            c.drawLine(
                margin,
                y + 19f,
                pageWidth - margin,
                y + 19f,
                Paint().apply {
                    color = cardStroke
                    strokeWidth = 1f
                }
            )
            y += 26f
        }

        /** Dessine un paragraphe avec retour à la ligne automatique via StaticLayout. */
        private fun drawWrappedText(text: String, color: Int, size: Float, bold: Boolean) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                this.textSize = size
                if (bold) typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val layout = StaticLayout.Builder.obtain(
                text,
                0,
                text.length,
                paint,
                (contentWidth - 8f).toInt()
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

            ensureSpace(layout.height + 6f)
            val c = canvas ?: return
            c.save()
            c.translate(margin + 4f, y)
            layout.draw(c)
            c.restore()
            y += layout.height + 4f
        }

        /** Dessine le numéro de page en pied de page A4. */
        private fun drawPageFooter() {
            val c = canvas ?: return
            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkMuted
                textSize = 9f
            }
            c.drawText("NutriScan — Page $pageNumber", margin, pageHeight - 18f, footerPaint)
        }
    }

    companion object {
        private const val EXPORTS_DIR = "exports"

        /** Déduit un nom de fichier .pdf propre à partir d'un URI ou d'un libellé système. */
        internal fun resolvePdfFileName(
            uriString: String,
            queriedDisplayName: String? = null,
            fallbackTimestamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        ): String {
            val fromQuery = queriedDisplayName?.trim().orEmpty()
            val fromPath = uriString.substringBefore('?').substringAfterLast('/').trim()
            val candidate = when {
                fromQuery.isNotBlank() -> fromQuery
                fromPath.isNotBlank() -> fromPath
                else -> "nutriscan_report_$fallbackTimestamp.pdf"
            }.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            return if (candidate.endsWith(".pdf", ignoreCase = true)) candidate else "$candidate.pdf"
        }
    }
}
