package com.example.nutriscan.domain.models

/** Catégories de rappels locaux supportées par NutriScan. */
enum class ReminderCategory {
    MEAL,
    WALK,
    WATER
}

/** Créneau horaire quotidien associé à un identifiant unique d'alarme. */
data class ReminderSlot(
    val requestCode: Int,
    val hourOfDay: Int,
    val minute: Int,
    val category: ReminderCategory
)

/** Configuration d'activité physique et créneaux de marche adaptés au profil. */
data class WalkReminderConfig(
    val normalizedActivityLevel: String,
    val durationMinutes: Int,
    val targetSteps: Int,
    val slots: List<ReminderSlot>
)

/** Configuration de suivi et créneaux diurnes pour les rappels d'hydratation. */
data class WaterReminderConfig(
    val dailyGoalMl: Int,
    val consumedTodayMl: Int,
    val remainingMl: Int,
    val isGoalReached: Boolean,
    val slots: List<ReminderSlot>
)

/** Plan complet et immuable des rappels repas, marche et eau pour l'utilisateur actif. */
data class ReminderPlan(
    val mealRemindersEnabled: Boolean,
    val walkRemindersEnabled: Boolean,
    val waterRemindersEnabled: Boolean,
    val activityLevelCode: String,
    val languageCode: String,
    val walkConfig: WalkReminderConfig,
    val waterConfig: WaterReminderConfig
)
