package com.example.nutriscan.data.data_sources.remote.dto.ai

/**
 * Schéma de réponse brute de l'API Gemini Vision contenant le texte généré par le modèle.
 */
data class GeminiResponseDto(
    val candidates: List<GeminiCandidateDto>? = null
)

data class GeminiCandidateDto(
    val content: GeminiContentResponseDto? = null
)

data class GeminiContentResponseDto(
    val parts: List<GeminiPartResponseDto>? = null
)

data class GeminiPartResponseDto(
    val text: String? = null
)
