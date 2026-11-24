package com.example.nutriscan.data.repositories.models

/**
 * Modèle intermédiaire « de repository » regroupant les attributs communs
 * issus du DTO distant (OpenFoodFacts / IA) et de l'entité locale Room.
 * Fait le pont entre les sources de données (cf. pattern Note.kt de Crypto).
 */
data class ProductData(
    val barcode: String,
    val name: String,
    val brands: String,
    val imageUrl: String?,
    val thumbnailSmallUrl: String?,
    val quantity: String,
    val servingSize: String,
    val nutriScoreGrade: String,
    val novaGroup: Int?,
    val ingredientsText: String,
    val allergens: List<String>,
    val categories: List<String>,
    val calories: Double,
    val proteins: Double,
    val carbs: Double,
    val sugars: Double,
    val fat: Double,
    val saturatedFat: Double,
    val fiber: Double,
    val salt: Double
)
