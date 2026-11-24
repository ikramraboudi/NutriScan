package com.example.nutriscan.data.repositories.models

/**
 * Modèle de repository représentant un aliment détecté par IA sur une photo de repas.
 */
data class DetectedFoodData(
    val name: String,
    val grams: Double,
    val calories: Double,
    val proteins: Double,
    val carbs: Double,
    val fat: Double,
    val confidence: Double
)
