package com.example.nutriscan.domain.models

/**
 * Modèle métier des objectifs nutritionnels et du profil utilisateur.
 */
data class NutritionGoal(
    val id: Int = 1,
    val userName: String = "Utilisateur NutriScan",
    val dailyCalories: Int = 2000,
    val dailyProteinsGrams: Int = 130,
    val dailyCarbsGrams: Int = 220,
    val dailyFatGrams: Int = 65,
    val allergies: List<String> = emptyList(),
    val healthConditions: List<HealthCondition> = emptyList(),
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
    val languageCode: String = "fr",
    val userId: String = "guest"
)
