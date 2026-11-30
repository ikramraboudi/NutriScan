package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.AuthRepository
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.HydrationRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.ReportExportRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.data.repositories.models.toNutritionGoal
import com.example.nutriscan.data.repositories.models.toReportExportData
import com.example.nutriscan.domain.models.ActivityAdviceType
import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.models.NutritionReportData
import com.example.nutriscan.domain.models.ReportPeriod
import com.example.nutriscan.domain.models.ReportValidationStatus
import com.example.nutriscan.domain.models.WeeklyStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case préparant les données complètes de progression, validation (zone 85–115 %)
 * et conseils puis générant un rapport PDF exportable pour la Journée ou la Semaine.
 */
class GenerateNutritionPdfReportUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val goalRepository: GoalRepository,
    private val mealRepository: MealRepository,
    private val hydrationRepository: HydrationRepository,
    private val getWeeklyStatsUseCase: GetWeeklyStatsUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val reportExportRepository: ReportExportRepository
) {

    /** Génère le PDF (Jour ou Semaine) et émet l'URI prête au partage. */
    operator fun invoke(
        period: ReportPeriod,
        dateStr: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    ): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            val reportData = buildReportData(period = period, dateStr = dateStr)
            val fileUri = reportExportRepository.exportNutritionReportPdf(reportData.toReportExportData())
            emit(Resource.Success(fileUri))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "PDF export error"))
        }
    }

    /** Agrège utilisateur, repas, hydratation, stats, conseils et statut de validation. */
    suspend fun buildReportData(
        period: ReportPeriod,
        dateStr: String
    ): NutritionReportData {
        val currentUser = authRepository.getCurrentUser()
        val goal = goalRepository.getGoal()?.toNutritionGoal() ?: NutritionGoal()
        val weeklyStats = getWeeklyStatsUseCase(dateStr)
            .first { it is Resource.Success }
            .data ?: WeeklyStats()
        val recommendations = getRecommendationsUseCase(dateStr)
            .first { it is Resource.Success }
            .data ?: emptyList()
        val waterMl = hydrationRepository.observeWaterMl(dateStr).first()

        val displayName = currentUser?.fullName?.ifBlank { goal.userName } ?: goal.userName
        val username = currentUser?.username ?: ""

        val safeGoalCal = goal.dailyCalories.coerceAtLeast(1)

        return if (period == ReportPeriod.DAILY) {
            val meals = mealRepository.observeEntriesByDate(dateStr).first().map { it.toMealEntry() }
            val consumedCal = meals.sumOf { it.calories }.roundToInt()
            val proteins = meals.sumOf { it.proteins }.roundToInt()
            val carbs = meals.sumOf { it.carbs }.roundToInt()
            val fat = meals.sumOf { it.fat }.roundToInt()

            val (status, pct) = evaluateValidation(consumedCal, safeGoalCal, hasEntries = meals.isNotEmpty())

            NutritionReportData(
                userFullName = displayName,
                username = username,
                period = ReportPeriod.DAILY,
                periodLabel = dateStr,
                languageCode = goal.languageCode,
                consumedCalories = consumedCal,
                goalCalories = goal.dailyCalories,
                proteinsGrams = proteins,
                goalProteins = goal.dailyProteinsGrams,
                carbsGrams = carbs,
                goalCarbs = goal.dailyCarbsGrams,
                fatGrams = fat,
                goalFat = goal.dailyFatGrams,
                waterMl = waterMl,
                waterGoalMl = 2000,
                activityLevelCode = weeklyStats.activityLevelCode,
                estimatedTdee = weeklyStats.estimatedTdee,
                streakDays = weeklyStats.streakDays,
                daysGoalMetCount = weeklyStats.daysGoalMetCount,
                meals = meals,
                dailyBreakdown = weeklyStats.days,
                recommendations = recommendations,
                activityAdviceType = weeklyStats.activityAdviceType,
                validationStatus = status,
                validationPercentage = pct
            )
        } else {
            val days = weeklyStats.days
            val startDate = days.firstOrNull()?.date ?: dateStr
            val endDate = days.lastOrNull()?.date ?: dateStr
            val meals = mealRepository.observeEntriesBetween(startDate, endDate).first().map { it.toMealEntry() }

            val activeDaysCount = days.count { it.calories > 0 }.coerceAtLeast(1)
            val avgCal = weeklyStats.averageCalories.roundToInt()
            val avgProteins = (days.sumOf { it.proteins } / activeDaysCount).roundToInt()
            val avgCarbs = (days.sumOf { it.carbs } / activeDaysCount).roundToInt()
            val avgFat = (days.sumOf { it.fat } / activeDaysCount).roundToInt()

            val (status, pct) = evaluateValidation(avgCal, safeGoalCal, hasEntries = meals.isNotEmpty())

            NutritionReportData(
                userFullName = displayName,
                username = username,
                period = ReportPeriod.WEEKLY,
                periodLabel = "$startDate → $endDate",
                languageCode = goal.languageCode,
                consumedCalories = avgCal,
                goalCalories = goal.dailyCalories,
                proteinsGrams = avgProteins,
                goalProteins = goal.dailyProteinsGrams,
                carbsGrams = avgCarbs,
                goalCarbs = goal.dailyCarbsGrams,
                fatGrams = avgFat,
                goalFat = goal.dailyFatGrams,
                waterMl = waterMl,
                waterGoalMl = 2000,
                activityLevelCode = weeklyStats.activityLevelCode,
                estimatedTdee = weeklyStats.estimatedTdee,
                streakDays = weeklyStats.streakDays,
                daysGoalMetCount = weeklyStats.daysGoalMetCount,
                meals = meals,
                dailyBreakdown = days,
                recommendations = recommendations,
                activityAdviceType = weeklyStats.activityAdviceType,
                validationStatus = status,
                validationPercentage = pct
            )
        }
    }

    /** Évalue le statut calorique par rapport à la zone cible 85-115 %. */
    private fun evaluateValidation(
        consumedCalories: Int,
        goalCalories: Int,
        hasEntries: Boolean
    ): Pair<ReportValidationStatus, Int> {
        if (!hasEntries || consumedCalories <= 0) {
            return ReportValidationStatus.INSUFFICIENT to 0
        }
        val pct = ((consumedCalories.toDouble() / goalCalories.coerceAtLeast(1)) * 100.0).roundToInt()
        val status = when {
            pct in 85..115 -> ReportValidationStatus.GOAL_MET
            pct > 115 -> ReportValidationStatus.EXCEEDED
            else -> ReportValidationStatus.INSUFFICIENT
        }
        return status to pct
    }
}
