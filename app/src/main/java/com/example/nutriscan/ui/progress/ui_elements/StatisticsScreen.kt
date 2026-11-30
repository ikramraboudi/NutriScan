package com.example.nutriscan.ui.progress.ui_elements

import com.example.nutriscan.ui.progress.state_holder.ProgressState

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.ActivityAdviceType
import com.example.nutriscan.domain.models.DayStat
import com.example.nutriscan.domain.models.ReportPeriod
import com.example.nutriscan.domain.models.WeeklyStats
import com.example.nutriscan.ui.components.HatchedMacroPill
import com.example.nutriscan.ui.components.StatisticsSkeleton
import com.example.nutriscan.ui.components.localizedActivityLabel
import com.example.nutriscan.ui.components.shortDayAbbreviation
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber
import kotlin.math.roundToInt

/**
 * Écran d'analyse statistique et de progression hebdomadaire.
 * Affiche les métriques clés, les apports sur 7 jours, les stats d'activité,
 * les moyennes de macronutriments, l'export PDF et l'historique complet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    state: ProgressState,
    onNavigateToHistory: () -> Unit,
    onExportPdf: (ReportPeriod) -> Unit = {},
    onClearExportedPdf: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val stats = state.weeklyStats
    val scrollState = rememberScrollState()
    var showExportDialog by remember { mutableStateOf(false) }

    val shareTitle = stringResource(R.string.export_pdf_share_title)
    LaunchedEffect(state.exportedPdfUri) {
        val uriString = state.exportedPdfUri ?: return@LaunchedEffect
        val parsedUri = Uri.parse(uriString)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, parsedUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, shareTitle))
        onClearExportedPdf()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.stats_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (state.isLoading && stats == null) {
            StatisticsSkeleton(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cartes de synthèse clés
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = stringResource(R.string.metric_average),
                    value = "${stats?.averageCalories?.roundToInt() ?: 0}",
                    unit = stringResource(R.string.kcal_per_day_unit),
                    icon = Icons.Default.LocalFireDepartment,
                    color = MacroProtein,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = stringResource(R.string.metric_goal),
                    value = "${stats?.daysGoalMetCount ?: 0}/7",
                    unit = stringResource(R.string.days_unit),
                    icon = Icons.Default.CheckCircle,
                    color = PrimaryGreen,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = stringResource(R.string.metric_streak),
                    value = "${stats?.streakDays ?: 0}",
                    unit = stringResource(R.string.days_unit),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    color = PrimaryDarkGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // Graphique à barres des calories sur 7 jours
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.weekly_intake_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = stringResource(R.string.weekly_intake_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val days = stats?.days ?: emptyList()
                    val goalCalories = stats?.goalCalories ?: 2000
                    CalorieBarChart(days = days, goalCalories = goalCalories)
                }
            }

            // Statistiques d'activité physique liées au profil avec courbe colorée
            ActivityStatsCard(stats = stats ?: WeeklyStats())

            // Répartition moyenne des macronutriments
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.macros_average_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    val days = stats?.days ?: emptyList()
                    val avgProteins = if (days.isNotEmpty()) days.sumOf { it.proteins } / days.size else 0.0
                    val avgCarbs = if (days.isNotEmpty()) days.sumOf { it.carbs } / days.size else 0.0
                    val avgFat = if (days.isNotEmpty()) days.sumOf { it.fat } / days.size else 0.0

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        HatchedMacroPill(
                            name = stringResource(R.string.protein),
                            currentGrams = avgProteins,
                            goalGrams = stats?.goalProteins ?: 130,
                            color = MacroProtein,
                            modifier = Modifier.weight(1f)
                        )
                        HatchedMacroPill(
                            name = stringResource(R.string.carbs),
                            currentGrams = avgCarbs,
                            goalGrams = stats?.goalCarbs ?: 220,
                            color = MacroCarbs,
                            modifier = Modifier.weight(1f)
                        )
                        HatchedMacroPill(
                            name = stringResource(R.string.fat),
                            currentGrams = avgFat,
                            goalGrams = stats?.goalFat ?: 65,
                            color = MacroFat,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Accès vers l'historique complet des repas
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onNavigateToHistory),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(PrimaryLightContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.full_meal_history_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.full_meal_history_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Ouvrir",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            // Export PDF du progrès, des conseils et de la validation (Jour / Semaine)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !state.isExportingPdf) { showExportDialog = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.30f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isExportingPdf) {
                            CircularProgressIndicator(
                                color = PrimaryGreen,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = stringResource(R.string.export_pdf_btn),
                                tint = PrimaryGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.export_pdf_btn),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.export_pdf_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.export_pdf_dialog_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showExportDialog = false
                            onExportPdf(ReportPeriod.DAILY)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.export_pdf_daily),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showExportDialog = false
                            onExportPdf(ReportPeriod.WEEKLY)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.export_pdf_weekly),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }
}

/** Carte KPI compacte affichant une valeur clé (moyenne, objectif, série). */
@Composable
private fun MetricCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Graphique à barres sur 7 jours avec ligne cible en pointillés et couleurs de statut. */
@Composable
private fun CalorieBarChart(days: List<DayStat>, goalCalories: Int) {
    val maxDayCalories = (days.maxOfOrNull { it.calories } ?: 0.0).toFloat()
    val maxScale = maxOf(goalCalories * 1.25f, maxDayCalories * 1.1f, 1500f)
    val goalFraction = (goalCalories.toFloat() / maxScale).coerceIn(0.05f, 0.95f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            // Ligne horizontale de référence pour l'objectif calorique (zone de barres = 136dp centrée entre valeurs et labels)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 22.dp)
                    .height(136.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val y = size.height * (1f - goalFraction)
                    drawLine(
                        color = PrimaryGreen.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { day ->
                    val fraction = (day.calories.toFloat() / maxScale).coerceIn(0.03f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                        label = "bar_anim"
                    )

                    val barColor = when {
                        day.calories == 0.0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        day.isGoalMet -> PrimaryGreen
                        day.calories > goalCalories * 1.15 -> AlertRed
                        else -> WarningAmber
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Box(
                                    modifier = Modifier.height(18.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (day.calories > 0) {
                                        Text(
                                            text = "${day.calories.toInt()}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .fillMaxHeight(animatedFraction)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(barColor)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier.height(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = shortDayAbbreviation(day.dayLabel),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dashed_goal_label, goalCalories),
                fontSize = 11.sp,
                color = PrimaryGreen,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.chart_legend),
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Carte d'activité physique affichant BMR, TDEE, dépense active, courbe et conseil. */
@Composable
private fun ActivityStatsCard(stats: WeeklyStats) {
    val activityCode = stats.activityLevelCode.uppercase()
    val accentColor = when (activityCode) {
        "SEDENTARY" -> AlertRed
        "LIGHT" -> WarningAmber
        "MODERATE" -> PrimaryGreen
        else -> Color(0xFF00897B)
    }
    val targetProgress = when (activityCode) {
        "SEDENTARY" -> 0.12f
        "LIGHT" -> 0.34f
        "MODERATE" -> 0.56f
        "VERY_ACTIVE" -> 0.78f
        "EXTRA_ACTIVE" -> 0.92f
        else -> 0.56f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.activity_stats_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = stringResource(R.string.activity_stats_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = localizedActivityLabel(activityCode),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityMetricPill(
                    label = stringResource(R.string.activity_burn_label),
                    value = "+${stats.estimatedActivityBurn} kcal",
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f)
                )
                ActivityMetricPill(
                    label = stringResource(R.string.activity_tdee_label),
                    value = "${stats.estimatedTdee} kcal",
                    accentColor = PrimaryDarkGreen,
                    modifier = Modifier.weight(1f)
                )
                ActivityMetricPill(
                    label = stringResource(R.string.activity_bmr_label),
                    value = "${stats.estimatedBmr} kcal",
                    accentColor = MacroProtein,
                    modifier = Modifier.weight(1f)
                )
            }

            ActivityLevelCurve(
                targetProgress = targetProgress,
                accentColor = accentColor
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (activityCode == "SEDENTARY" || activityCode == "LIGHT") {
                        Icons.AutoMirrored.Filled.DirectionsRun
                    } else {
                        Icons.Default.TipsAndUpdates
                    },
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedActivityAdvice(stats.activityAdviceType),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Pastille affichant une métrique d'activité (Actif, TDEE ou BMR). */
@Composable
private fun ActivityMetricPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Courbe cubique de Bézier colorée situant le niveau d'activité (compatible RTL). */
@Composable
private fun ActivityLevelCurve(
    targetProgress: Float,
    accentColor: Color
) {
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0.05f, 0.95f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "activity_curve_dot"
    )
    val trackBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    val curveGradientColors = listOf(
        AlertRed,
        WarningAmber,
        PrimaryGreen,
        Color(0xFF00897B)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 10.dp.toPx()
            val topY = 14.dp.toPx()
            val bottomY = h - 12.dp.toPx()
            val isRtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl

            // Convertit un ratio 0..1 en coordonnée X (inversée en RTL)
            fun mapX(t: Float): Float {
                val ltrX = padX + (w - 2f * padX) * t
                return if (isRtl) w - ltrX else ltrX
            }

            // Évalue le point (x, y) sur la courbe cubique de Bézier pour t dans [0, 1]
            fun bezierPoint(t: Float): Offset {
                val u = 1f - t
                val x0 = mapX(0f)
                val x1 = mapX(0.35f)
                val x2 = mapX(0.65f)
                val x3 = mapX(1f)
                val y0 = bottomY
                val y1 = bottomY - (bottomY - topY) * 0.08f
                val y2 = topY + (bottomY - topY) * 0.08f
                val y3 = topY

                val x = u * u * u * x0 + 3f * u * u * t * x1 + 3f * u * t * t * x2 + t * t * t * x3
                val y = u * u * u * y0 + 3f * u * u * t * y1 + 3f * u * t * t * y2 + t * t * t * y3
                return Offset(x, y)
            }

            val linePath = Path()
            val areaPath = Path()
            val steps = 40
            for (i in 0..steps) {
                val pt = bezierPoint(i / steps.toFloat())
                if (i == 0) {
                    linePath.moveTo(pt.x, pt.y)
                    areaPath.moveTo(pt.x, bottomY)
                    areaPath.lineTo(pt.x, pt.y)
                } else {
                    linePath.lineTo(pt.x, pt.y)
                    areaPath.lineTo(pt.x, pt.y)
                }
            }
            val endPt = bezierPoint(1f)
            areaPath.lineTo(endPt.x, bottomY)
            areaPath.close()

            val orderedColors = if (isRtl) curveGradientColors.reversed() else curveGradientColors

            // Ligne de base discrète
            drawLine(
                color = trackBg,
                start = Offset(padX, bottomY),
                end = Offset(w - padX, bottomY),
                strokeWidth = 2.dp.toPx()
            )

            // Aire colorée sous la courbe
            drawPath(
                path = areaPath,
                brush = Brush.horizontalGradient(
                    colors = orderedColors.map { it.copy(alpha = 0.16f) }
                )
            )

            // Courbe colorée continue
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(colors = orderedColors),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Repères de position des niveaux
            listOf(0.12f, 0.34f, 0.56f, 0.78f, 0.92f).forEach { milestone ->
                val p = bezierPoint(milestone)
                drawCircle(
                    color = Color.White.copy(alpha = 0.75f),
                    radius = 2.5.dp.toPx(),
                    center = p
                )
            }

            // Curseur lumineux exact sur la courbe pour le profil actuel
            val indicator = bezierPoint(animatedProgress)
            drawCircle(
                color = accentColor.copy(alpha = 0.25f),
                radius = 11.dp.toPx(),
                center = indicator
            )
            drawCircle(
                color = accentColor,
                radius = 6.dp.toPx(),
                center = indicator
            )
            drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = indicator
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.activity_curve_low),
                fontSize = 10.sp,
                color = AlertRed,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = stringResource(R.string.activity_curve_moderate),
                fontSize = 10.sp,
                color = PrimaryGreen,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = stringResource(R.string.activity_curve_intense),
                fontSize = 10.sp,
                color = Color(0xFF00897B),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/** Traduit le code conseil d'activité physique vers sa ressource localisée. */
@Composable
private fun localizedActivityAdvice(adviceType: ActivityAdviceType): String {
    return when (adviceType) {
        ActivityAdviceType.PRACTICE_SPORT -> stringResource(R.string.activity_advice_practice_sport)
        ActivityAdviceType.WALK_MORE -> stringResource(R.string.activity_advice_walk_more)
        ActivityAdviceType.KEEP_GOOD_PACE -> stringResource(R.string.activity_advice_keep_pace)
        ActivityAdviceType.MODERATE_BOOST -> stringResource(R.string.activity_advice_moderate_boost)
        ActivityAdviceType.EXCELLENT_MOMENTUM -> stringResource(R.string.activity_advice_excellent)
    }
}
