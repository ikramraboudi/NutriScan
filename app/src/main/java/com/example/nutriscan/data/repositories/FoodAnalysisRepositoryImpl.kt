package com.example.nutriscan.data.repositories

import android.util.Base64
import com.example.nutriscan.BuildConfig
import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.remote.FoodRecognitionApi
import com.example.nutriscan.data.data_sources.remote.dto.ai.FoodRecognitionResponseDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiContentDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiGenerationConfigDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiInlineDataDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiPartDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.GeminiRequestDto
import com.example.nutriscan.data.data_sources.remote.dto.ai.toDetectedFoodData
import com.example.nutriscan.data.repositories.models.DetectedFoodData
import com.google.gson.Gson
import java.io.IOException
import javax.inject.Inject

/**
 * Implémentation du repository de vision IA utilisant l'API Gemini pour analyser les photos de repas.
 */
class FoodAnalysisRepositoryImpl @Inject constructor(
    private val api: FoodRecognitionApi
) : FoodAnalysisRepository {

    private val gson = Gson()

    /** Encode l'image en Base64, interroge Gemini Vision en JSON et mappe les aliments détectés. */
    override suspend fun analyzeMealPhoto(imageBytes: ByteArray): List<DetectedFoodData> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            throw IllegalStateException("Clé API Gemini non configurée dans local.properties (GEMINI_API_KEY).")
        }

        val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
        val prompt = """
            Tu es un nutritionniste expert. Analyse cette photo de repas.
            Identifie chaque aliment visible sur le plat ou dans l'assiette.
            Estime avec précision :
            - "name": nom usuel en français
            - "grams": portion estimée en grammes
            - "calories": calories totales estimées (kcal)
            - "proteins": protéines en grammes
            - "carbohydrates": glucides en grammes
            - "fat": lipides en grammes
            - "confidence": niveau de certitude (valeur entre 0.1 et 1.0)
            
            Réponds UNIQUEMENT avec un objet JSON strict au format :
            {
              "foods": [
                {
                  "name": "...",
                  "grams": 150.0,
                  "calories": 250.0,
                  "proteins": 20.0,
                  "carbohydrates": 15.0,
                  "fat": 8.0,
                  "confidence": 0.95
                }
              ]
            }
        """.trimIndent()

        val mimeType = detectImageMimeType(imageBytes)
        val request = GeminiRequestDto(
            contents = listOf(
                GeminiContentDto(
                    parts = listOf(
                        GeminiPartDto(text = prompt),
                        GeminiPartDto(
                            inline_data = GeminiInlineDataDto(
                                mime_type = mimeType,
                                data = base64Image
                            )
                        )
                    )
                )
            ),
            generationConfig = GeminiGenerationConfigDto(response_mime_type = "application/json")
        )

        val response = api.analyzeMealPhoto(
            model = Constants.GEMINI_MODEL,
            apiKey = apiKey,
            request = request
        )

        val textResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IOException("Réponse vide du modèle de vision IA.")

        val parsed = try {
            gson.fromJson(textResponse, FoodRecognitionResponseDto::class.java)
        } catch (e: Exception) {
            throw IOException("Impossible de décoder la réponse JSON de l'IA : ${e.message}")
        }

        val foods = parsed.foods?.map { it.toDetectedFoodData() } ?: emptyList()
        if (foods.isEmpty()) {
            throw IOException("Aucun aliment n'a pu être identifié sur cette photo.")
        }
        return foods
    }

    companion object {
        /**
         * Détecte le vrai type MIME (PNG, WebP ou JPEG) à partir des octets d'en-tête de l'image.
         */
        fun detectImageMimeType(bytes: ByteArray): String {
            if (bytes.size >= 8 &&
                bytes[0] == 0x89.toByte() &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x4E.toByte() &&
                bytes[3] == 0x47.toByte()
            ) {
                return "image/png"
            }
            if (bytes.size >= 12 &&
                bytes[0] == 0x52.toByte() &&
                bytes[1] == 0x49.toByte() &&
                bytes[2] == 0x46.toByte() &&
                bytes[3] == 0x46.toByte() &&
                bytes[8] == 0x57.toByte() &&
                bytes[9] == 0x45.toByte() &&
                bytes[10] == 0x42.toByte() &&
                bytes[11] == 0x50.toByte()
            ) {
                return "image/webp"
            }
            return "image/jpeg"
        }
    }
}
