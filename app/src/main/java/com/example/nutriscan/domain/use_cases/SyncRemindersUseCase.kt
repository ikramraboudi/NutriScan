package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.HydrationRepository
import com.example.nutriscan.data.repositories.ReminderRepository
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import com.example.nutriscan.data.repositories.models.toNutritionGoal
import com.example.nutriscan.data.repositories.models.toReminderPlanData
import com.example.nutriscan.domain.models.NutritionGoal
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Use case coordonnant la lecture du profil actif et de l'hydratation du jour
 * pour synchroniser les rappels locaux (repas, marche, eau) via ReminderRepository.
 */
class SyncRemindersUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val hydrationRepository: HydrationRepository,
    private val reminderRepository: ReminderRepository,
    private val buildReminderPlanUseCase: BuildReminderPlanUseCase
) {

    /** Lit les préférences du profil actif et planifie ou annule chaque type de rappel. */
    suspend operator fun invoke(overrideGoal: NutritionGoal? = null) {
        val goal = overrideGoal ?: (goalRepository.getGoal() ?: NutritionGoalData()).toNutritionGoal()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val todayWaterMl = hydrationRepository.observeWaterMl(today).firstOrNull() ?: 0
        val plan = buildReminderPlanUseCase(goal = goal, consumedWaterTodayMl = todayWaterMl)
        reminderRepository.syncReminders(plan.toReminderPlanData())
    }
}
