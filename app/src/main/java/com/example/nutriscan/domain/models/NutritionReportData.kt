package com.example.nutriscan.domain.models

/**
 * Période couverte par un rapport PDF nutritionnel.
 */
enum class ReportPeriod {
    DAILY,
    WEEKLY
}

/**
 * Statut de validation des apports caloriques par rapport à la cible (zone 85–115 %).
 */
enum class ReportValidationStatus {
    GOAL_MET,
    INSUFFICIENT,
    EXCEEDED
}

/**
 * Modèle métier pur regroupant l'ensemble des données du bilan nutritionnel à exporter en PDF.
 */
data class NutritionReportData(
    val userFullName: String,
    val username: String,
    val period: ReportPeriod,
    val periodLabel: String,
    val languageCode: String = "fr",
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
    val meals: List<MealEntry>,
    val dailyBreakdown: List<DayStat>,
    val recommendations: List<Recommendation>,
    val activityAdviceType: ActivityAdviceType,
    val validationStatus: ReportValidationStatus,
    val validationPercentage: Int
)
