package com.example.nutriscan.domain.models

/**
 * Modèle métier d'un aliment identifié par l'IA sur une photo.
 */
data class DetectedFood(
    val name: String,
    val grams: Double,
    val calories: Double,
    val proteins: Double,
    val carbs: Double,
    val fat: Double,
    val confidence: Double
)
