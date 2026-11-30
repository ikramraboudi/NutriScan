package com.example.nutriscan.data.repositories.models

/** Catégorie de rappel manipulée par la couche data/notifications. */
enum class ReminderCategoryData {
    MEAL,
    WALK,
    WATER
}

/** Créneau horaire d'alarme locale utilisé par le planificateur data. */
data class ReminderSlotData(
    val requestCode: Int,
    val hourOfDay: Int,
    val minute: Int,
    val category: ReminderCategoryData
)

/** Données complètes de synchronisation des rappels locaux (repas, marche, eau). */
data class ReminderPlanData(
    val mealRemindersEnabled: Boolean,
    val walkRemindersEnabled: Boolean,
    val waterRemindersEnabled: Boolean,
    val activityLevelCode: String,
    val languageCode: String,
    val walkDurationMinutes: Int,
    val walkTargetSteps: Int,
    val walkSlots: List<ReminderSlotData>,
    val waterGoalMl: Int,
    val consumedWaterTodayMl: Int,
    val remainingWaterMl: Int,
    val waterSlots: List<ReminderSlotData>
)
