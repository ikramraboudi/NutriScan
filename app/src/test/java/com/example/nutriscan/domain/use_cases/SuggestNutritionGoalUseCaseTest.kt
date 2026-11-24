package com.example.nutriscan.domain.use_cases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires du calcul de suggestion des objectifs nutritionnels selon la formule de Mifflin-St Jeor.
 */
class SuggestNutritionGoalUseCaseTest {

    private lateinit var suggestNutritionGoalUseCase: SuggestNutritionGoalUseCase

    @Before
    fun setUp() {
        suggestNutritionGoalUseCase = SuggestNutritionGoalUseCase()
    }

    @Test
    fun `suggest goal for male with maintenance produces correct Mifflin-St Jeor calculation`() {
        val goal = suggestNutritionGoalUseCase(
            weightKg = 70.0,
            heightCm = 175.0,
            age = 25,
            gender = "MALE",
            activityLevel = "MODERATE",
            goalType = "MAINTAIN",
            allergies = listOf("Arachides")
        )

        assertEquals(2594, goal.dailyCalories)
        assertEquals(140, goal.dailyProteinsGrams)
        assertEquals(81, goal.dailyFatGrams)
        assertEquals(326, goal.dailyCarbsGrams)
        assertEquals(listOf("Arachides"), goal.allergies)
        assertEquals("MALE", goal.gender)
    }

    @Test
    fun `suggest goal for female with weight loss respects calorie deficit and safety minimum`() {
        val goal = suggestNutritionGoalUseCase(
            weightKg = 60.0,
            heightCm = 165.0,
            age = 30,
            gender = "FEMALE",
            activityLevel = "SEDENTARY",
            goalType = "LOSE"
        )

        // Minimum calorique de sécurité garanti à 1200 kcal
        assertEquals(1200, goal.dailyCalories)
        assertEquals(120, goal.dailyProteinsGrams)
        assertEquals(40, goal.dailyFatGrams)
        assertEquals(90, goal.dailyCarbsGrams)
        assertEquals("FEMALE", goal.gender)
    }

    @Test
    fun `suggest goal with weight gain increases calories properly`() {
        val goalMaintain = suggestNutritionGoalUseCase(
            weightKg = 75.0,
            heightCm = 180.0,
            age = 22,
            gender = "MALE",
            activityLevel = "LIGHT",
            goalType = "MAINTAIN"
        )

        val goalGain = suggestNutritionGoalUseCase(
            weightKg = 75.0,
            heightCm = 180.0,
            age = 22,
            gender = "MALE",
            activityLevel = "LIGHT",
            goalType = "GAIN"
        )

        assertTrue(goalGain.dailyCalories > goalMaintain.dailyCalories)
        assertEquals(350, goalGain.dailyCalories - goalMaintain.dailyCalories)
    }
}
