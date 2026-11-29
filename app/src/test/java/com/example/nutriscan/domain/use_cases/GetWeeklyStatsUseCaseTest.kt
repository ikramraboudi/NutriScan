package com.example.nutriscan.domain.use_cases

import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.MealEntryData
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import com.example.nutriscan.domain.models.ActivityAdviceType
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetWeeklyStatsUseCaseTest {

    private val mealRepository = mockk<MealRepository>()
    private val goalRepository = mockk<GoalRepository>()

    @Test
    fun `sedentary profile computes lower activity burn and recommends practicing sport`() = runTest {
        every { mealRepository.observeEntriesBetween(any(), any()) } returns flowOf(emptyList())
        every { goalRepository.observeGoal() } returns flowOf(
            NutritionGoalData(
                weightKg = 70.0,
                heightCm = 175.0,
                age = 25,
                gender = "MALE",
                activityLevel = "SEDENTARY",
                dailyCalories = 2000
            )
        )

        val useCase = GetWeeklyStatsUseCase(mealRepository, goalRepository)

        useCase("2026-11-29").test {
            val result = awaitItem()
            assertTrue(result is Resource.Success)
            val stats = result.data!!
            // BMR = (10*70) + (6.25*175) - (5*25) + 5 = 1673.75 -> 1674
            // TDEE = 1673.75 * 1.2 = 2008.5 -> 2009
            assertEquals("SEDENTARY", stats.activityLevelCode)
            assertEquals(1674, stats.estimatedBmr)
            assertEquals(2009, stats.estimatedTdee)
            assertEquals(335, stats.estimatedActivityBurn)
            assertEquals(ActivityAdviceType.PRACTICE_SPORT, stats.activityAdviceType)
            awaitComplete()
        }
    }

    @Test
    fun `light profile recommends walking more`() = runTest {
        every { mealRepository.observeEntriesBetween(any(), any()) } returns flowOf(emptyList())
        every { goalRepository.observeGoal() } returns flowOf(
            NutritionGoalData(activityLevel = "LIGHT")
        )

        val useCase = GetWeeklyStatsUseCase(mealRepository, goalRepository)

        useCase("2026-11-29").test {
            val stats = awaitItem().data!!
            assertEquals("LIGHT", stats.activityLevelCode)
            assertEquals(ActivityAdviceType.WALK_MORE, stats.activityAdviceType)
            awaitComplete()
        }
    }

    @Test
    fun `moderate profile recommends cardio boost when intake greatly exceeds TDEE`() = runTest {
        every { mealRepository.observeEntriesBetween(any(), any()) } returns flowOf(
            listOf(
                MealEntryData(
                    foodName = "Menu xl",
                    mealType = "DINNER",
                    grams = 600.0,
                    calories = 3400.0,
                    proteins = 90.0,
                    carbs = 350.0,
                    fat = 140.0,
                    date = "2026-11-29"
                )
            )
        )
        every { goalRepository.observeGoal() } returns flowOf(
            NutritionGoalData(
                weightKg = 70.0,
                heightCm = 175.0,
                age = 25,
                gender = "MALE",
                activityLevel = "MODERATE"
            )
        )

        val useCase = GetWeeklyStatsUseCase(mealRepository, goalRepository)

        useCase("2026-11-29").test {
            val stats = awaitItem().data!!
            assertEquals("MODERATE", stats.activityLevelCode)
            assertEquals(ActivityAdviceType.MODERATE_BOOST, stats.activityAdviceType)
            assertTrue(stats.calorieBalance > 0)
            awaitComplete()
        }
    }

    @Test
    fun `very active profile computes higher burn and excellent momentum advice`() = runTest {
        every { mealRepository.observeEntriesBetween(any(), any()) } returns flowOf(emptyList())
        every { goalRepository.observeGoal() } returns flowOf(
            NutritionGoalData(
                weightKg = 70.0,
                heightCm = 175.0,
                age = 25,
                gender = "MALE",
                activityLevel = "VERY_ACTIVE"
            )
        )

        val useCase = GetWeeklyStatsUseCase(mealRepository, goalRepository)

        useCase("2026-11-29").test {
            val stats = awaitItem().data!!
            assertEquals("VERY_ACTIVE", stats.activityLevelCode)
            // 1673.75 * 1.725 = 2887.22 -> 2887 ; burn = 1213
            assertEquals(2887, stats.estimatedTdee)
            assertEquals(1213, stats.estimatedActivityBurn)
            assertEquals(ActivityAdviceType.EXCELLENT_MOMENTUM, stats.activityAdviceType)
            awaitComplete()
        }
    }
}
