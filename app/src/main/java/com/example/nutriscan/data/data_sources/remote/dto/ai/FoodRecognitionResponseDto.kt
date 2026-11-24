package com.example.nutriscan.data.data_sources.remote.dto.ai

/**
 * Schéma JSON structuré demandé à Gemini contenant la liste des aliments reconnus.
 */
data class FoodRecognitionResponseDto(
    val foods: List<DetectedFoodDto>? = emptyList()
)
