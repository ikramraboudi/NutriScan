package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.DetectedFoodData

/**
 * Interface du repository pour l'analyse visuelle de photos de plats via l'IA de vision.
 */
interface FoodAnalysisRepository {

    /**
     * Analyse les octets compressés d'une photo d'assiette et retourne les aliments détectés
     * avec leurs macronutriments, calories et confiance.
     */
    suspend fun analyzeMealPhoto(imageBytes: ByteArray): List<DetectedFoodData>
}
