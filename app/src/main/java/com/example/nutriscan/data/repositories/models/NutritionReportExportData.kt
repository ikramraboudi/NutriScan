package com.example.nutriscan.data.repositories.models

import com.example.nutriscan.domain.models.NutritionReportData
import com.example.nutriscan.domain.models.ReportPeriod
import kotlin.math.roundToInt

/**
 * Modèle de repository utilisé pour la génération du document PDF nutritionnel.
 */
data class ReportMealItemData(
    val foodName: String,
    val mealType: String,
    val grams: Int,
    val calories: Int,
    val proteins: Int,
    val carbs: Int,
    val fat: Int,
    val date: String
)

data class ReportDayBreakdownData(
    val date: String,
    val dayLabel: String,
    val calories: Int,
    val proteins: Int,
    val carbs: Int,
    val fat: Int,
    val isGoalMet: Boolean
)

data class ReportRecommendationItemData(
    val title: String,
    val description: String,
    val category: String,
    val isPositive: Boolean
)

data class NutritionReportExportData(
    val userFullName: String,
    val username: String,
    val isWeekly: Boolean,
    val periodLabel: String,
    val languageCode: String,
    val consumedCalories: Int,
    val goalCalories: Int,
    val proteinsGrams: Int,
    val goalProteins: Int,
    val carbsGrams: Int,
    val goalCarbs: Int,
    val fatGrams: Int,
    val goalFat: Int,
    val waterMl: Int,
    val waterGoalMl: Int,
    val activityLevelCode: String,
    val estimatedTdee: Int,
    val streakDays: Int,
    val daysGoalMetCount: Int,
    val meals: List<ReportMealItemData>,
    val dailyBreakdown: List<ReportDayBreakdownData>,
    val recommendations: List<ReportRecommendationItemData>,
    val activityAdviceCode: String,
    val validationStatusCode: String,
    val validationPercentage: Int
)

/** Convertit le bilan métier NutritionReportData en modèle exportable PDF. */
fun NutritionReportData.toReportExportData(): NutritionReportExportData {
    return NutritionReportExportData(
        userFullName = userFullName,
        username = username,
        isWeekly = period == ReportPeriod.WEEKLY,
        periodLabel = periodLabel,
        languageCode = languageCode,
        consumedCalories = consumedCalories,
        goalCalories = goalCalories,
        proteinsGrams = proteinsGrams,
        goalProteins = goalProteins,
        carbsGrams = carbsGrams,
        goalCarbs = goalCarbs,
        fatGrams = fatGrams,
        goalFat = goalFat,
        waterMl = waterMl,
        waterGoalMl = waterGoalMl,
        activityLevelCode = activityLevelCode,
        estimatedTdee = estimatedTdee,
        streakDays = streakDays,
        daysGoalMetCount = daysGoalMetCount,
        meals = meals.map { meal ->
            ReportMealItemData(
                foodName = meal.foodName,
                mealType = meal.mealType.name,
                grams = meal.grams.roundToInt(),
                calories = meal.calories.roundToInt(),
                proteins = meal.proteins.roundToInt(),
                carbs = meal.carbs.roundToInt(),
                fat = meal.fat.roundToInt(),
                date = meal.date
            )
        },
        dailyBreakdown = dailyBreakdown.map { day ->
            ReportDayBreakdownData(
                date = day.date,
                dayLabel = day.dayLabel,
                calories = day.calories.roundToInt(),
                proteins = day.proteins.roundToInt(),
                carbs = day.carbs.roundToInt(),
                fat = day.fat.roundToInt(),
                isGoalMet = day.isGoalMet
            )
        },
        recommendations = recommendations.map { rec ->
            ReportRecommendationItemData(
                title = rec.title,
                description = rec.description,
                category = rec.category,
                isPositive = rec.isPositive
            )
        },
        activityAdviceCode = activityAdviceType.name,
        validationStatusCode = validationStatus.name,
        validationPercentage = validationPercentage
    )
}
