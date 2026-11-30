package com.example.nutriscan.data.data_sources.local.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nutriscan.data.repositories.models.NutritionGoalData

/**
 * Entité Room stockant le profil utilisateur, ses objectifs et ses allergies.
 */
@Entity(tableName = "nutrition_goals")
data class NutritionGoalEntity(
    @PrimaryKey
    val userId: String = "guest",
    val id: Int = 1,
    val userName: String = "Utilisateur NutriScan",
    val dailyCalories: Int = 2000,
    val dailyProteinsGrams: Int = 130,
    val dailyCarbsGrams: Int = 220,
    val dailyFatGrams: Int = 65,
    val allergies: List<String> = emptyList(),
    val healthConditions: List<String> = emptyList(),
    val weightKg: Double = 70.0,
    val heightCm: Double = 175.0,
    val age: Int = 25,
    val gender: String = "MALE",
    val activityLevel: String = "MODERATE",
    val goalType: String = "MAINTAIN",
    val notificationsEnabled: Boolean = true,
    val walkRemindersEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val languageCode: String = "fr"
)

/** Convertit l'entité Room NutritionGoalEntity vers NutritionGoalData. */
fun NutritionGoalEntity.toNutritionGoalData(): NutritionGoalData {
    return NutritionGoalData(
        id = id,
        userName = userName,
        dailyCalories = dailyCalories,
        dailyProteinsGrams = dailyProteinsGrams,
        dailyCarbsGrams = dailyCarbsGrams,
        dailyFatGrams = dailyFatGrams,
        allergies = allergies,
        healthConditions = healthConditions,
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        gender = gender,
        activityLevel = activityLevel,
        goalType = goalType,
        notificationsEnabled = notificationsEnabled,
        walkRemindersEnabled = walkRemindersEnabled,
        waterRemindersEnabled = waterRemindersEnabled,
        darkModeEnabled = darkModeEnabled,
        languageCode = languageCode,
        userId = userId
    )
}

/** Convertit NutritionGoalData vers l'entité Room pour sauvegarde. */
fun NutritionGoalData.toNutritionGoalEntity(): NutritionGoalEntity {
    return NutritionGoalEntity(
        userId = userId,
        id = id,
        userName = userName,
        dailyCalories = dailyCalories,
        dailyProteinsGrams = dailyProteinsGrams,
        dailyCarbsGrams = dailyCarbsGrams,
        dailyFatGrams = dailyFatGrams,
        allergies = allergies,
        healthConditions = healthConditions,
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        gender = gender,
        activityLevel = activityLevel,
        goalType = goalType,
        notificationsEnabled = notificationsEnabled,
        walkRemindersEnabled = walkRemindersEnabled,
        waterRemindersEnabled = waterRemindersEnabled,
        darkModeEnabled = darkModeEnabled,
        languageCode = languageCode
    )
}
