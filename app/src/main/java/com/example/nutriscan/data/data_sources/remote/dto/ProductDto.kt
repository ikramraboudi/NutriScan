package com.example.nutriscan.data.data_sources.remote.dto

import com.example.nutriscan.data.repositories.models.ProductData

/**
 * DTO distant représentant un produit alimentaire selon le schéma JSON d'Open Food Facts.
 */
data class ProductDto(
    val code: String? = null,
    val product_name: String? = null,
    val brands: String? = null,
    val image_url: String? = null,
    val image_front_small_url: String? = null,
    val quantity: String? = null,
    val serving_size: String? = null,
    val nutriscore_grade: String? = null,
    val nova_group: Int? = null,
    val ingredients_text: String? = null,
    val allergens_tags: List<String>? = emptyList(),
    val categories_tags: List<String>? = emptyList(),
    val nutriments: NutrimentsDto? = null
)

/**
 * Fonction d'extension de mapping convertissant le DTO remote en modèle de repository ProductData.
 */
fun ProductDto.toProductData(): ProductData {
    return ProductData(
        barcode = code ?: "",
        name = product_name ?: "Produit inconnu",
        brands = brands ?: "",
        imageUrl = image_url,
        thumbnailSmallUrl = image_front_small_url,
        quantity = quantity ?: "",
        servingSize = serving_size ?: "",
        nutriScoreGrade = nutriscore_grade?.uppercase() ?: "UNKNOWN",
        novaGroup = nova_group,
        ingredientsText = ingredients_text ?: "",
        allergens = allergens_tags ?: emptyList(),
        categories = categories_tags ?: emptyList(),
        calories = nutriments?.energy_kcal_100g ?: 0.0,
        proteins = nutriments?.proteins_100g ?: 0.0,
        carbs = nutriments?.carbohydrates_100g ?: 0.0,
        sugars = nutriments?.sugars_100g ?: 0.0,
        fat = nutriments?.fat_100g ?: 0.0,
        saturatedFat = nutriments?.saturated_fat_100g ?: 0.0,
        fiber = nutriments?.fiber_100g ?: 0.0,
        salt = nutriments?.salt_100g ?: 0.0
    )
}
