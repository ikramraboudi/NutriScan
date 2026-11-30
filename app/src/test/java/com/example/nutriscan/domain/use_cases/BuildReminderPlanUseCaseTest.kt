package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.HydrationRepository
import com.example.nutriscan.data.repositories.ReminderRepository
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import com.example.nutriscan.data.repositories.models.ReminderPlanData
import com.example.nutriscan.domain.models.NutritionGoal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires vérifiant la génération des plans de rappels de marche (par niveau d'activité),
 * les rappels diurnes d'eau et la synchronisation via SyncRemindersUseCase.
 */
class BuildReminderPlanUseCaseTest {

    private lateinit var buildReminderPlanUseCase: BuildReminderPlanUseCase

    @Before
    fun setUp() {
        buildReminderPlanUseCase = BuildReminderPlanUseCase()
    }

    @Test
    fun `sedentary activity gets gentle 15 min walk breaks and 3000 step target`() {
        val config = buildReminderPlanUseCase.buildWalkConfig("Sédentaire")

        assertEquals("SEDENTARY", config.normalizedActivityLevel)
        assertEquals(15, config.durationMinutes)
        assertEquals(3000, config.targetSteps)
        assertEquals(2, config.slots.size)
    }

    @Test
    fun `very active and extra active get adapted duration and slots`() {
        val veryActive = buildReminderPlanUseCase.buildWalkConfig("VERY_ACTIVE")
        val extraActive = buildReminderPlanUseCase.buildWalkConfig("EXTRA_ACTIVE")

        assertEquals(30, veryActive.durationMinutes)
        assertEquals(10000, veryActive.targetSteps)
        assertEquals(2, veryActive.slots.size)

        assertEquals(20, extraActive.durationMinutes)
        assertEquals(12000, extraActive.targetSteps)
        assertEquals(1, extraActive.slots.size)
    }

    @Test
    fun `water reminder plan computes remaining ml and goal reached state`() {
        val partial = buildReminderPlanUseCase.buildWaterConfig(consumedTodayMl = 1250)
        assertEquals(5, partial.slots.size)
        assertEquals(750, partial.remainingMl)
        assertFalse(partial.isGoalReached)

        val reached = buildReminderPlanUseCase.buildWaterConfig(consumedTodayMl = 2250)
        assertEquals(0, reached.remainingMl)
        assertTrue(reached.isGoalReached)
    }

    @Test
    fun `sync reminders use case reads active profile and water intake before syncing repository`() = runTest {
        val goalRepo = mockk<GoalRepository>()
        val hydrationRepo = mockk<HydrationRepository>()
        val reminderRepo = mockk<ReminderRepository>()
        val capturedPlan = slot<ReminderPlanData>()

        coEvery { goalRepo.getGoal() } returns NutritionGoalData(
            activityLevel = "MODERATE",
            notificationsEnabled = true,
            walkRemindersEnabled = true,
            waterRemindersEnabled = false,
            languageCode = "ar"
        )
        every { hydrationRepo.observeWaterMl(any()) } returns flowOf(1000)
        coEvery { reminderRepo.syncReminders(capture(capturedPlan)) } returns Unit

        val syncUseCase = SyncRemindersUseCase(goalRepo, hydrationRepo, reminderRepo, buildReminderPlanUseCase)
        syncUseCase()

        coVerify(exactly = 1) { reminderRepo.syncReminders(any()) }
        assertTrue(capturedPlan.captured.mealRemindersEnabled)
        assertTrue(capturedPlan.captured.walkRemindersEnabled)
        assertFalse(capturedPlan.captured.waterRemindersEnabled)
        assertEquals("MODERATE", capturedPlan.captured.activityLevelCode)
        assertEquals("ar", capturedPlan.captured.languageCode)
        assertEquals(1000, capturedPlan.captured.remainingWaterMl)
    }
}
