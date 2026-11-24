package com.example.nutriscan.data.data_sources.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO distant représentant les valeurs nutritionnelles pour 100g reçues de l'API Open Food Facts.
 */
data class NutrimentsDto(
    @SerializedName("energy-kcal_100g")
    val energy_kcal_100g: Double? = null,
    @SerializedName("proteins_100g")
    val proteins_100g: Double? = null,
    @SerializedName("carbohydrates_100g")
    val carbohydrates_100g: Double? = null,
    @SerializedName("sugars_100g")
    val sugars_100g: Double? = null,
    @SerializedName("fat_100g")
    val fat_100g: Double? = null,
    @SerializedName("saturated-fat_100g")
    val saturated_fat_100g: Double? = null,
    @SerializedName("fiber_100g")
    val fiber_100g: Double? = null,
    @SerializedName("salt_100g")
    val salt_100g: Double? = null,
    @SerializedName("sodium_100g")
    val sodium_100g: Double? = null
)
