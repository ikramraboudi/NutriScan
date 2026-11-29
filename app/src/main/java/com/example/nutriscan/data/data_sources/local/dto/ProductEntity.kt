package com.example.nutriscan.data.data_sources.local.dto

import androidx.room.Entity
import com.example.nutriscan.data.repositories.models.ProductData

/**
 * Entité Room représentant un produit alimentaire stocké localement.
 * Sert de cache disque pour le mode hors-ligne et d'historique de consultation par utilisateur.
 */
@Entity(tableName = "products", primaryKeys = ["userId", "barcode"])
data class ProductEntity(
    val userId: String = "guest",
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
    val salt: Double,
    val scannedAt: Long = System.currentTimeMillis(),
    val isScanned: Boolean = true
)

/**
 * Mappe l'entité locale Room vers le modèle de repository ProductData.
 */
fun ProductEntity.toProductData(): ProductData {
    return ProductData(
        barcode = barcode,
        name = name,
        brands = brands,
        imageUrl = imageUrl,
        thumbnailSmallUrl = thumbnailSmallUrl,
        quantity = quantity,
        servingSize = servingSize,
        nutriScoreGrade = nutriScoreGrade,
        novaGroup = novaGroup,
        ingredientsText = ingredientsText,
        allergens = allergens,
        categories = categories,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        sugars = sugars,
        fat = fat,
        saturatedFat = saturatedFat,
        fiber = fiber,
        salt = salt
    )
}

/**
 * Mappe le modèle de repository ProductData vers l'entité locale Room pour persistance.
 */
fun ProductData.toProductEntity(
    scannedAt: Long = System.currentTimeMillis(),
    isScanned: Boolean = true,
    userId: String = "guest"
): ProductEntity {
    return ProductEntity(
        userId = userId,
        barcode = barcode,
        name = name,
        brands = brands,
        imageUrl = imageUrl,
        thumbnailSmallUrl = thumbnailSmallUrl,
        quantity = quantity,
        servingSize = servingSize,
        nutriScoreGrade = nutriScoreGrade,
        novaGroup = novaGroup,
        ingredientsText = ingredientsText,
        allergens = allergens,
        categories = categories,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        sugars = sugars,
        fat = fat,
        saturatedFat = saturatedFat,
        fiber = fiber,
        salt = salt,
        scannedAt = scannedAt,
        isScanned = isScanned
    )
}
