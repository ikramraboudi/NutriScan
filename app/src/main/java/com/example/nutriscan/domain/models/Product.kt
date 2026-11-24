package com.example.nutriscan.domain.models

/**
 * Modèle métier pur représentant un produit alimentaire.
 * Totalement découplé des DTOs distants ou entités Room.
 */
data class Product(
    val barcode: String,
    val name: String,
    val brands: String,
    val imageUrl: String?,
    val thumbnailSmallUrl: String?,
    val quantity: String,
    val servingSize: String,
    val nutriScore: NutriScore,
    val novaGroup: Int?,
    val ingredientsText: String,
    val allergens: List<String>,
    val categories: List<String>,
    val nutriments: Nutriments,
    val healthScore: HealthScore? = null
)
