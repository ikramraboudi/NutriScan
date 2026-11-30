package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.ReminderPlanData

/**
 * Interface du repository gérant la planification et l'annulation des rappels locaux
 * (repas, activité de marche et hydratation).
 */
interface ReminderRepository {
    /** Synchronise les alarmes et notifications selon les préférences de l'utilisateur actif. */
    suspend fun syncReminders(plan: ReminderPlanData)
}
