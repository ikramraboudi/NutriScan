package com.example.nutriscan.data.repositories

import android.app.Application
import com.example.nutriscan.data.notifications.NutriReminderScheduler
import com.example.nutriscan.data.repositories.models.ReminderPlanData
import javax.inject.Inject

/**
 * Implémentation de ReminderRepository planifiant et annulant les rappels locaux Android
 * (repas, marche selon activité, eau à boire).
 */
class ReminderRepositoryImpl @Inject constructor(
    private val application: Application
) : ReminderRepository {

    /** Délègue la synchronisation des alarmes locales à NutriReminderScheduler. */
    override suspend fun syncReminders(plan: ReminderPlanData) {
        NutriReminderScheduler.syncReminders(application, plan)
    }
}
