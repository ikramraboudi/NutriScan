package com.example.nutriscan.data.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.nutriscan.common.MealReminderScheduler
import com.example.nutriscan.data.repositories.models.ReminderCategoryData
import com.example.nutriscan.data.repositories.models.ReminderPlanData
import com.example.nutriscan.data.repositories.models.ReminderSlotData
import java.util.Calendar

/**
 * Planificateur local coordonnant les alarmes quotidiennes pour les repas,
 * la marche (selon le niveau d'activité) et l'hydratation (eau à boire).
 */
object NutriReminderScheduler {

    private val KNOWN_WALK_CODES = listOf(2001, 2002)
    private val KNOWN_WATER_CODES = listOf(3001, 3002, 3003, 3004, 3005)

    /** Synchronise les 3 types de rappels selon l'état du profil utilisateur actif. */
    fun syncReminders(context: Context, plan: ReminderPlanData) {
        val hasPermission = hasNotificationPermission(context)

        if (plan.mealRemindersEnabled && hasPermission) {
            MealReminderScheduler.scheduleDailyReminders(context)
        } else {
            MealReminderScheduler.cancelDailyReminders(context)
        }

        cancelSlots(context, KNOWN_WALK_CODES)
        if (plan.walkRemindersEnabled && hasPermission) {
            plan.walkSlots.forEach { slot ->
                scheduleSlot(context, slot)
            }
        }

        cancelSlots(context, KNOWN_WATER_CODES)
        if (plan.waterRemindersEnabled && hasPermission) {
            plan.waterSlots.forEach { slot ->
                scheduleSlot(context, slot)
            }
        }
    }

    /** Vérifie la permission POST_NOTIFICATIONS requise à partir d'Android 13. */
    private fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    /** Programme une alarme quotidienne répétitive pour un créneau marche ou eau. */
    private fun scheduleSlot(context: Context, slot: ReminderSlotData) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val categoryExtra = when (slot.category) {
            ReminderCategoryData.WALK -> NutriReminderReceiver.CATEGORY_WALK
            ReminderCategoryData.WATER -> NutriReminderReceiver.CATEGORY_WATER
            ReminderCategoryData.MEAL -> return
        }

        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, slot.hourOfDay)
            set(Calendar.MINUTE, slot.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, NutriReminderReceiver::class.java).apply {
            putExtra(NutriReminderReceiver.EXTRA_CATEGORY, categoryExtra)
            putExtra(NutriReminderReceiver.EXTRA_NOTIFICATION_ID, slot.requestCode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerCal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Ignore si l'appareil restreint la programmation d'alarmes
        }
    }

    /** Annule proprement un ensemble de créneaux marche ou hydratation via leurs requestCodes. */
    private fun cancelSlots(context: Context, requestCodes: List<Int>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        requestCodes.forEach { code ->
            val intent = Intent(context, NutriReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
        }
    }
}
