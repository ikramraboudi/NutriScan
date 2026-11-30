package com.example.nutriscan.domain.use_cases

import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.AuthRepository
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.HydrationRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.ReportExportRepository
import com.example.nutriscan.data.repositories.models.MealEntryData
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import com.example.nutriscan.data.repositories.models.UserData
import com.example.nutriscan.domain.models.ReportPeriod
import com.example.nutriscan.domain.models.ReportValidationStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateNutritionPdfReportUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val goalRepository = mockk<GoalRepository>()
    private val mealRepository = mockk<MealRepository>()
    private val hydrationRepository = mockk<HydrationRepository>()
    private val reportExportRepository = mockk<ReportExportRepository>()

    private fun createUseCase(): GenerateNutritionPdfReportUseCase {
        val getWeeklyStatsUseCase = GetWeeklyStatsUseCase(mealRepository, goalRepository)
        val getRecommendationsUseCase = GetRecommendationsUseCase(mealRepository, goalRepository)
        return GenerateNutritionPdfReportUseCase(
            authRepository = authRepository,
            goalRepository = goalRepository,
            mealRepository = mealRepository,
            hydrationRepository = hydrationRepository,
            getWeeklyStatsUseCase = getWeeklyStatsUseCase,
            getRecommendationsUseCase = getRecommendationsUseCase,
            reportExportRepository = reportExportRepository
        )
    }

    @Test
    fun `daily report marks validation GOAL_MET when calories are within 85 to 115 percent`() = runTest {
        val today = "2026-11-30"
        coEvery { authRepository.getCurrentUser() } returns UserData("u-1", "Youssef", "youssef99", "", 100L)
        val goal = NutritionGoalData(userName = "Youssef", dailyCalories = 2000, activityLevel = "MODERATE", languageCode = "fr")
        coEvery { goalRepository.getGoal() } returns goal
        every { goalRepository.observeGoal() } returns flowOf(goal)
        val meals = listOf(
            MealEntryData(
                foodName = "Poulet & Riz",
                mealType = "LUNCH",
                grams = 400.0,
                calories = 1900.0,
                proteins = 110.0,
                carbs = 200.0,
                fat = 55.0,
                date = today
            )
        )
        every { mealRepository.observeEntriesByDate(today) } returns flowOf(meals)
        every { mealRepository.observeEntriesBetween(any(), any()) } returns flowOf(meals)
        every { hydrationRepository.observeWaterMl(today) } returns flowOf(1500)
        coEvery { reportExportRepository.exportNutritionReportPdf(any()) } returns "content://test/day.pdf"

        val useCase = createUseCase()
        val data = useCase.buildReportData(ReportPeriod.DAILY, today)

        assertEquals("Youssef", data.userFullName)
        assertEquals(1900, data.consumedCalories)
        assertEquals(95, data.validationPercentage)
        assertEquals(ReportValidationStatus.GOAL_MET, data.validationStatus)
        assertEquals(1500, data.waterMl)
        assertTrue(data.recommendations.isNotEmpty())

        useCase(ReportPeriod.DAILY, today).test {
            assertTrue(awaitItem() is Resource.Loading)
            val result = awaitItem()
            assertTrue(result is Resource.Success)
            assertEquals("content://test/day.pdf", result.data)
            awaitComplete()
        }

        coVerify { reportExportRepository.exportNutritionReportPdf(match { !it.isWeekly && it.validationStatusCode == "GOAL_MET" }) }
    }

    @Test
    fun `weekly report marks validation EXCEEDED when weekly average exceeds 115 percent`() = runTest {
        val today = "2026-11-30"
        coEvery { authRepository.getCurrentUser() } returns UserData("u-2", "Sara", "sara", "", 100L)
        val goal = NutritionGoalData(userName = "Sara", dailyCalories = 1800, activityLevel = "LIGHT", languageCode = "en")
        coEvery { goalRepository.getGoal() } returns goal
        every { goalRepository.observeGoal() } returns flowOf(goal)
        val meals = listOf(
            MealEntryData(
                foodName = "Pizza",
                mealType = "DINNER",
                grams = 600.0,
                calories = 2400.0,
                proteins = 80.0,
                carbs = 260.0,
                fat = 100.0,
                date = today
            )
        )
        every { mealRepository.observeEntriesByDate(today) } returns flowOf(meals)
        every { mealRepository.observeEntriesBetween(any(), any()) } returns flowOf(meals)
        every { hydrationRepository.observeWaterMl(today) } returns flowOf(1000)
        coEvery { reportExportRepository.exportNutritionReportPdf(any()) } returns "content://test/week.pdf"

        val useCase = createUseCase()
        val data = useCase.buildReportData(ReportPeriod.WEEKLY, today)

        assertEquals(ReportPeriod.WEEKLY, data.period)
        assertEquals(2400, data.consumedCalories)
        assertEquals(ReportValidationStatus.EXCEEDED, data.validationStatus)
        assertEquals(133, data.validationPercentage)
        assertEquals(7, data.dailyBreakdown.size)
    }
}
