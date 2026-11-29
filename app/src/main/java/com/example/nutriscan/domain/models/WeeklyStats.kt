package com.example.nutriscan.domain.models

/**
 * Statistique nutritionnelle d'une journée donnée pour les graphiques.
 */
data class DayStat(
    val date: String,
    val dayLabel: String, // "Lun", "Mar", "Mer", etc.
    val calories: Double,
    val proteins: Double,
    val carbs: Double,
    val fat: Double,
    val isGoalMet: Boolean
)

/**
 * Recommandation courte associée au niveau d'activité physique de l'utilisateur.
 */
enum class ActivityAdviceType {
    PRACTICE_SPORT,
    WALK_MORE,
    KEEP_GOOD_PACE,
    MODERATE_BOOST,
    EXCELLENT_MOMENTUM
}

/**
 * Synthèse hebdomadaire des calories, macronutriments, série de jours et statistiques d'activité.
 */
data class WeeklyStats(
    val days: List<DayStat> = emptyList(),
    val averageCalories: Double = 0.0,
    val totalCalories: Double = 0.0,
    val streakDays: Int = 0,
    val daysGoalMetCount: Int = 0,
    val goalCalories: Int = 2000,
    val goalProteins: Int = 130,
    val goalCarbs: Int = 220,
    val goalFat: Int = 65,
    val activityLevelCode: String = "MODERATE",
    val estimatedBmr: Int = 1650,
    val estimatedTdee: Int = 2558,
    val estimatedActivityBurn: Int = 908,
    val calorieBalance: Int = 0,
    val activityAdviceType: ActivityAdviceType = ActivityAdviceType.KEEP_GOOD_PACE
)
