package com.example.nutriscan.data.data_sources.local.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nutriscan.data.repositories.models.MealEntryData

/**
 * Entité Room représentant une entrée de repas enregistrée dans le journal alimentaire.
 */
@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val foodName: String,
    val mealType: String, // BREAKFAST, LUNCH, DINNER, SNACK
    val grams: Double,
    val calories: Double,
    val proteins: Double,
    val carbs: Double,
    val fat: Double,
    val date: String,     // Format YYYY-MM-DD pour filtrage rapide
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val userId: String = "guest"
)

/** Convertit l'entité Room MealEntryEntity en modèle de repository MealEntryData. */
fun MealEntryEntity.toMealEntryData(): MealEntryData {
    return MealEntryData(
        id = id,
        foodName = foodName,
        mealType = mealType,
        grams = grams,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        fat = fat,
        date = date,
        timestamp = timestamp,
        imageUrl = imageUrl,
        userId = userId
    )
}

/** Convertit le modèle MealEntryData en entité Room pour persistance. */
fun MealEntryData.toMealEntryEntity(): MealEntryEntity {
    return MealEntryEntity(
        id = id,
        foodName = foodName,
        mealType = mealType,
        grams = grams,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        fat = fat,
        date = date,
        timestamp = timestamp,
        imageUrl = imageUrl,
        userId = userId
    )
}
