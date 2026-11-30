package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.NutritionGoal
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case calculant une suggestion personnalisée d'objectifs caloriques et de macronutriments
 * selon la formule scientifique de Mifflin-St Jeor :
 * - BMR Homme : (10 * poids) + (6.25 * taille) - (5 * âge) + 5
 * - BMR Femme : (10 * poids) + (6.25 * taille) - (5 * âge) - 161
 * - TDEE = BMR * coefficient d'activité
 * - Ajustement selon objectif (perte, maintien, prise de masse).
 */
class SuggestNutritionGoalUseCase @Inject constructor() {

    /** Calcule calories cibles (BMR -> TDEE -> objectif) et répartition P/L/G. */
    operator fun invoke(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: String,
        activityLevel: String,
        goalType: String,
        allergies: List<String> = emptyList()
    ): NutritionGoal {
        // 1. Calcul du Métabolisme de Base (BMR)
        val isMale = gender.equals("MALE", ignoreCase = true) || gender.equals("Homme", ignoreCase = true)
        val bmr = calculateBmr(weightKg = weightKg, heightCm = heightCm, age = age, gender = gender)

        // 2. Facteur d'activité physique
        val activityMultiplier = activityMultiplier(activityLevel)

        val tdee = bmr * activityMultiplier

        // 3. Ajustement selon l'objectif
        val adjustedCalories = when (goalType.uppercase()) {
            "LOSE", "PERDRE" -> (tdee - 400).coerceAtLeast(1200.0)
            "GAIN", "PRENDRE" -> tdee + 350
            else -> tdee // MAINTAIN
        }.roundToInt()

        // 4. Répartition des macronutriments
        // Protéines : environ 2.0g par kg de poids corporel (ou 25% de l'apport énergétique)
        val targetProteinsGrams = (weightKg * 2.0).roundToInt().coerceIn(60, 220)
        val proteinCalories = targetProteinsGrams * 4

        // Lipides : environ 28% des calories totales (9 kcal/g)
        val fatCalories = adjustedCalories * 0.28
        val targetFatGrams = (fatCalories / 9.0).roundToInt().coerceIn(40, 120)

        // Glucides : le reste des calories (4 kcal/g)
        val remainingCaloriesForCarbs = (adjustedCalories - proteinCalories - (targetFatGrams * 9)).coerceAtLeast(200)
        val targetCarbsGrams = (remainingCaloriesForCarbs / 4.0).roundToInt()

        return NutritionGoal(
            dailyCalories = adjustedCalories,
            dailyProteinsGrams = targetProteinsGrams,
            dailyCarbsGrams = targetCarbsGrams,
            dailyFatGrams = targetFatGrams,
            allergies = allergies,
            weightKg = weightKg,
            heightCm = heightCm,
            age = age,
            gender = if (isMale) "MALE" else "FEMALE",
            activityLevel = activityLevel,
            goalType = goalType
        )
    }

    companion object {
        /** Calcule le métabolisme de base selon la formule de Mifflin-St Jeor. */
        fun calculateBmr(weightKg: Double, heightCm: Double, age: Int, gender: String): Double {
            val isMale = gender.equals("MALE", ignoreCase = true) || gender.equals("Homme", ignoreCase = true)
            return (10 * weightKg) + (6.25 * heightCm) - (5 * age) + (if (isMale) 5 else -161)
        }

        /** Normalise le code de niveau d'activité (FR/EN -> code canonique). */
        fun normalizeActivityLevel(activityLevel: String): String {
            return when (activityLevel.trim().uppercase()) {
                "SEDENTARY", "SÉDENTAIRE" -> "SEDENTARY"
                "LIGHT", "LÉGER" -> "LIGHT"
                "MODERATE", "MODÉRÉ" -> "MODERATE"
                "VERY_ACTIVE", "TRÈS ACTIF", "INTENSE" -> "VERY_ACTIVE"
                "EXTRA_ACTIVE" -> "EXTRA_ACTIVE"
                else -> "MODERATE"
            }
        }

        /** Retourne le facteur multiplicateur d'activité physique (1.2 à 1.9). */
        fun activityMultiplier(activityLevel: String): Double {
            return when (normalizeActivityLevel(activityLevel)) {
                "SEDENTARY" -> 1.2
                "LIGHT" -> 1.375
                "MODERATE" -> 1.55
                "VERY_ACTIVE" -> 1.725
                "EXTRA_ACTIVE" -> 1.9
                else -> 1.55
            }
        }
    }
}
