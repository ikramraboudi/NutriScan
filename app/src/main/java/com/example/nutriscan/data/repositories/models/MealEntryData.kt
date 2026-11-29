package com.example.nutriscan.data.repositories.models

/**
 * Modèle de repository représentant une entrée de repas consommée.
 */
data class MealEntryData(
    val id: Long = 0,
    val foodName: String,
    val mealType: String,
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
