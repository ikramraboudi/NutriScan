package com.example.nutriscan.domain.use_cases

import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.MealEntryData
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires du calcul du résumé journalier (cumul calories, macros et comparaison aux objectifs).
 */
class GetDailySummaryUseCaseTest {

    private lateinit var mealRepository: MealRepository
    private lateinit var goalRepository: GoalRepository
    private lateinit var getDailySummaryUseCase: GetDailySummaryUseCase

    private val sampleGoalData = NutritionGoalData(
        id = 1,
        dailyCalories = 2000,
        dailyProteinsGrams = 150,
        dailyCarbsGrams = 200,
        dailyFatGrams = 60,
        allergies = emptyList(),
        weightKg = 70.0,
        heightCm = 175.0,
        age = 25,
        gender = "MALE",
        activityLevel = "MODERATE",
        goalType = "MAINTAIN"
    )

    private val sampleMealEntries = listOf(
        MealEntryData(
            id = 1L,
            foodName = "Omelette & Pain complet",
            mealType = "BREAKFAST",
            grams = 200.0,
            calories = 450.0,
            proteins = 28.0,
            carbs = 35.0,
            fat = 20.0,
            date = "2026-11-24",
            timestamp = 1000L
        ),
        MealEntryData(
            id = 2L,
            foodName = "Poulet riz brocolis",
            mealType = "LUNCH",
            grams = 350.0,
            calories = 650.0,
            proteins = 55.0,
            carbs = 70.0,
            fat = 15.0,
            date = "2026-11-24",
            timestamp = 2000L
        )
    )

    @Before
    fun setUp() {
        mealRepository = mockk()
        goalRepository = mockk()
        getDailySummaryUseCase = GetDailySummaryUseCase(
            mealRepository = mealRepository,
            goalRepository = goalRepository
        )
    }

    @Test
    fun `combines meal entries and goal to calculate exact daily totals and remaining macros`() = runTest {
        every { mealRepository.observeEntriesByDate("2026-11-24") } returns flowOf(sampleMealEntries)
        every { goalRepository.observeGoal() } returns flowOf(sampleGoalData)

        getDailySummaryUseCase("2026-11-24").test {
            val item = awaitItem()
            assertTrue(item is Resource.Success)

            val summary = (item as Resource.Success).data!!
            assertEquals("2026-11-24", summary.date)
            // 450.0 + 650.0 = 1100.0 kcal
            assertEquals(1100.0, summary.totalCalories, 0.01)
            // 28.0 + 55.0 = 83.0g
            assertEquals(83.0, summary.totalProteins, 0.01)
            // 35.0 + 70.0 = 105.0g
            assertEquals(105.0, summary.totalCarbs, 0.01)
            // 20.0 + 15.0 = 35.0g
            assertEquals(35.0, summary.totalFat, 0.01)

            // Objectifs
            assertEquals(2000, summary.goalCalories)
            assertEquals(150, summary.goalProteins)
            assertEquals(200, summary.goalCarbs)
            assertEquals(60, summary.goalFat)

            // Reste calorique
            assertEquals(900.0, summary.remainingCalories, 0.01)

            // Ratios
            assertEquals(0.55f, summary.calorieProgress, 0.01f)
            assertEquals(2, summary.entries.size)

            awaitComplete()
        }
    }

    @Test
    fun `when user has no entries, returns zero totals and default or saved goals`() = runTest {
        every { mealRepository.observeEntriesByDate("2026-11-25") } returns flowOf(emptyList())
        every { goalRepository.observeGoal() } returns flowOf(null)

        getDailySummaryUseCase("2026-11-25").test {
            val item = awaitItem()
            assertTrue(item is Resource.Success)

            val summary = (item as Resource.Success).data!!
            assertEquals(0.0, summary.totalCalories, 0.01)
            assertEquals(0.0, summary.totalProteins, 0.01)
            assertEquals(0.0, summary.totalCarbs, 0.01)
            assertEquals(0.0, summary.totalFat, 0.01)
            assertEquals(2000, summary.goalCalories)
            assertEquals(2000.0, summary.remainingCalories, 0.01)
            assertTrue(summary.entries.isEmpty())

            awaitComplete()
        }
    }
}
