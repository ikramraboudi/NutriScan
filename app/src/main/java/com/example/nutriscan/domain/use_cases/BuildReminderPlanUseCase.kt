package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.models.ReminderCategory
import com.example.nutriscan.domain.models.ReminderPlan
import com.example.nutriscan.domain.models.ReminderSlot
import com.example.nutriscan.domain.models.WalkReminderConfig
import com.example.nutriscan.domain.models.WaterReminderConfig
import javax.inject.Inject

/**
 * Use case pur calculant les créneaux et objectifs des rappels de marche (adaptés au niveau d'activité)
 * et des rappels d'eau sur la plage diurne (sans aucun import Android/Room).
 */
class BuildReminderPlanUseCase @Inject constructor() {

    /** Construit le plan de rappels repas, marche et hydratation à partir du profil et de l'eau bue. */
    operator fun invoke(
        goal: NutritionGoal,
        consumedWaterTodayMl: Int = 0,
        dailyWaterGoalMl: Int = DEFAULT_WATER_GOAL_ML
    ): ReminderPlan {
        val walkConfig = buildWalkConfig(goal.activityLevel)
        val waterConfig = buildWaterConfig(consumedWaterTodayMl, dailyWaterGoalMl)

        return ReminderPlan(
            mealRemindersEnabled = goal.notificationsEnabled,
            walkRemindersEnabled = goal.walkRemindersEnabled,
            waterRemindersEnabled = goal.waterRemindersEnabled,
            activityLevelCode = walkConfig.normalizedActivityLevel,
            languageCode = goal.languageCode.ifBlank { "fr" },
            walkConfig = walkConfig,
            waterConfig = waterConfig
        )
    }

    /** Retourne la durée, l'objectif de pas et les créneaux de marche adaptés au niveau d'activité. */
    fun buildWalkConfig(activityLevel: String): WalkReminderConfig {
        val normalized = SuggestNutritionGoalUseCase.normalizeActivityLevel(activityLevel)
        return when (normalized) {
            "SEDENTARY" -> WalkReminderConfig(
                normalizedActivityLevel = normalized,
                durationMinutes = 15,
                targetSteps = 3000,
                slots = listOf(
                    ReminderSlot(WALK_MORNING_REQUEST_CODE, 10, 30, ReminderCategory.WALK),
                    ReminderSlot(WALK_AFTERNOON_REQUEST_CODE, 16, 30, ReminderCategory.WALK)
                )
            )
            "LIGHT" -> WalkReminderConfig(
                normalizedActivityLevel = normalized,
                durationMinutes = 20,
                targetSteps = 5000,
                slots = listOf(
                    ReminderSlot(WALK_MORNING_REQUEST_CODE, 10, 30, ReminderCategory.WALK),
                    ReminderSlot(WALK_AFTERNOON_REQUEST_CODE, 17, 0, ReminderCategory.WALK)
                )
            )
            "MODERATE" -> WalkReminderConfig(
                normalizedActivityLevel = normalized,
                durationMinutes = 25,
                targetSteps = 7500,
                slots = listOf(
                    ReminderSlot(WALK_MORNING_REQUEST_CODE, 11, 0, ReminderCategory.WALK),
                    ReminderSlot(WALK_AFTERNOON_REQUEST_CODE, 17, 30, ReminderCategory.WALK)
                )
            )
            "VERY_ACTIVE" -> WalkReminderConfig(
                normalizedActivityLevel = normalized,
                durationMinutes = 30,
                targetSteps = 10000,
                slots = listOf(
                    ReminderSlot(WALK_MORNING_REQUEST_CODE, 10, 0, ReminderCategory.WALK),
                    ReminderSlot(WALK_AFTERNOON_REQUEST_CODE, 18, 0, ReminderCategory.WALK)
                )
            )
            else -> WalkReminderConfig(
                normalizedActivityLevel = "EXTRA_ACTIVE",
                durationMinutes = 20,
                targetSteps = 12000,
                slots = listOf(
                    ReminderSlot(WALK_MORNING_REQUEST_CODE, 17, 30, ReminderCategory.WALK)
                )
            )
        }
    }

    /** Construit la grille diurne des rappels d'hydratation (toutes les 2h30 de 09h à 19h). */
    fun buildWaterConfig(
        consumedTodayMl: Int,
        dailyGoalMl: Int = DEFAULT_WATER_GOAL_ML
    ): WaterReminderConfig {
        val safeGoal = dailyGoalMl.coerceAtLeast(500)
        val safeConsumed = consumedTodayMl.coerceAtLeast(0)
        val remaining = (safeGoal - safeConsumed).coerceAtLeast(0)
        val slots = listOf(
            ReminderSlot(WATER_BASE_REQUEST_CODE + 0, 9, 0, ReminderCategory.WATER),
            ReminderSlot(WATER_BASE_REQUEST_CODE + 1, 11, 30, ReminderCategory.WATER),
            ReminderSlot(WATER_BASE_REQUEST_CODE + 2, 14, 0, ReminderCategory.WATER),
            ReminderSlot(WATER_BASE_REQUEST_CODE + 3, 16, 30, ReminderCategory.WATER),
            ReminderSlot(WATER_BASE_REQUEST_CODE + 4, 19, 0, ReminderCategory.WATER)
        )
        return WaterReminderConfig(
            dailyGoalMl = safeGoal,
            consumedTodayMl = safeConsumed,
            remainingMl = remaining,
            isGoalReached = safeConsumed >= safeGoal,
            slots = slots
        )
    }

    companion object {
        const val DEFAULT_WATER_GOAL_ML = 2000
        const val WALK_MORNING_REQUEST_CODE = 2001
        const val WALK_AFTERNOON_REQUEST_CODE = 2002
        const val WATER_BASE_REQUEST_CODE = 3001
    }
}
