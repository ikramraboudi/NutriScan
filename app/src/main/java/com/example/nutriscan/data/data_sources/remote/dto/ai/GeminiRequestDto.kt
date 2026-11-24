package com.example.nutriscan.data.data_sources.remote.dto.ai

/**
 * Schéma de requête REST vers l'endpoint generateContent de l'API Gemini.
 */
data class GeminiRequestDto(
    val contents: List<GeminiContentDto>,
    val generationConfig: GeminiGenerationConfigDto? = null
)

data class GeminiContentDto(
    val parts: List<GeminiPartDto>
)

data class GeminiPartDto(
    val text: String? = null,
    val inline_data: GeminiInlineDataDto? = null
)

data class GeminiInlineDataDto(
    val mime_type: String = "image/jpeg",
    val data: String // Image encodée en base64
)

data class GeminiGenerationConfigDto(
    val response_mime_type: String = "application/json"
)
