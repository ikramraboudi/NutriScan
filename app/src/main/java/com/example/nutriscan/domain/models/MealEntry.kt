package com.example.nutriscan.domain.models

/**
 * Modèle métier d'une entrée de repas dans le journal alimentaire.
 */
data class MealEntry(
    val id: Long = 0,
    val foodName: String,
    val mealType: MealType,
    val grams: Double,
    val calories: Double,
    val proteins: Double,
    val carbs: Double,
    val fat: Double,
    val date: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val userId: String = "guest"
)
