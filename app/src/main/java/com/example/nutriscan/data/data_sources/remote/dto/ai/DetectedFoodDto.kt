package com.example.nutriscan.data.data_sources.remote.dto.ai

import com.example.nutriscan.data.repositories.models.DetectedFoodData

/**
 * DTO distant représentant un aliment identifié par l'IA Gemini.
 */
data class DetectedFoodDto(
    val name: String? = null,
    val grams: Double? = null,
    val calories: Double? = null,
    val proteins: Double? = null,
    val carbohydrates: Double? = null,
    val fat: Double? = null,
    val confidence: Double? = null
)

/**
 * Fonction d'extension de mapping vers le modèle de repository DetectedFoodData.
 */
fun DetectedFoodDto.toDetectedFoodData(): DetectedFoodData {
    return DetectedFoodData(
        name = name ?: "Aliment non identifié",
        grams = grams ?: 100.0,
        calories = calories ?: 0.0,
        proteins = proteins ?: 0.0,
        carbs = carbohydrates ?: 0.0,
        fat = fat ?: 0.0,
        confidence = confidence ?: 0.8
    )
}
