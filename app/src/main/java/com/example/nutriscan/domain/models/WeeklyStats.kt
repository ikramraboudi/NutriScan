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
 * Synthèse hebdomadaire des calories, macronutriments et série de jours (streak).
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
    val goalFat: Int = 65
)
