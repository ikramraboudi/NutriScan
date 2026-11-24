package com.example.nutriscan.domain.models

/**
 * Modèle métier des valeurs nutritionnelles pour 100g.
 */
data class Nutriments(
    val calories: Double = 0.0,
    val proteins: Double = 0.0,
    val carbs: Double = 0.0,
    val sugars: Double = 0.0,
    val fat: Double = 0.0,
    val saturatedFat: Double = 0.0,
    val fiber: Double = 0.0,
    val salt: Double = 0.0
)
