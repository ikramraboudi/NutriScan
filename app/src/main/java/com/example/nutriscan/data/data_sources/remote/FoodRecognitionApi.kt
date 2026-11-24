package com.example.nutriscan.data.data_sources.remote

import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiRequestDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiResponseDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface Retrofit vers l'API de vision Google Gemini pour la reconnaissance de plats.
 */
interface FoodRecognitionApi {

    /**
     * Analyse l'image d'un repas encodée en base64 et retourne une estimation structurée en JSON.
     */
    @POST("v1beta/models/{model}:generateContent")
    suspend fun analyzeMealPhoto(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequestDto
    ): GeminiResponseDto
}
