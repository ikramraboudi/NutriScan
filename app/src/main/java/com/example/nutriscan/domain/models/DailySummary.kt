package com.example.nutriscan.domain.models

/**
 * Résumé nutritionnel de la journée : cumuls calories/macros, comparaison avec les objectifs.
 */
data class DailySummary(
    val date: String,
    val totalCalories: Double = 0.0,
    val totalProteins: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val goalCalories: Int = 2000,
    val goalProteins: Int = 130,
    val goalCarbs: Int = 220,
    val goalFat: Int = 65,
    val entries: List<MealEntry> = emptyList()
) {
    /**
     * Calories restantes pour atteindre l'objectif sans le dépasser.
     */
    val remainingCalories: Double
        get() = (goalCalories - totalCalories).coerceAtLeast(0.0)

    /**
     * Pourcentage de progression calorique (0.0 à 1.0+).
     */
    val calorieProgress: Float
        get() = if (goalCalories > 0) (totalCalories / goalCalories).toFloat().coerceIn(0f, 1.5f) else 0f
}
