package com.example.nutriscan.ui.profile.state_holder

import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.NutritionGoal

/**
 * État immuable pour le profil utilisateur, le calcul d'objectifs Mifflin-St Jeor et les restrictions d'allergènes.
 */
data class ProfileState(
    val isLoading: Boolean = false,
    val goal: NutritionGoal? = null,
    val userName: String = "Utilisateur NutriScan",
    val weightKg: String = "70",
    val heightCm: String = "175",
    val age: String = "25",
    val gender: String = "MALE",
    val activityLevel: String = "MODERATE",
    val goalType: String = "MAINTAIN",
    val dailyCalories: String = "2000",
    val dailyProteins: String = "130",
    val dailyCarbs: String = "220",
    val dailyFat: String = "65",
    val allergies: List<String> = emptyList(),
    val healthConditions: List<HealthCondition> = emptyList(),
    val notificationsEnabled: Boolean = true,
    val walkRemindersEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true,
    val walkDurationMinutes: Int = 25,
    val walkTargetSteps: Int = 7500,
    val darkModeEnabled: Boolean = false,
    val languageCode: String = "fr",
    val avatarUri: String? = null,
    val avatarVersion: Long = 0L,
    val isUpdatingPhoto: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)
