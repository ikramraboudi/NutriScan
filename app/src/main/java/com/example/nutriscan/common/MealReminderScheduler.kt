package com.example.nutriscan.common

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.nutriscan.R
import java.util.Calendar

/**
 * Planificateur local de rappels de repas quotidiens (déjeuner 12h30 et dîner 19h30).
 */
object MealReminderScheduler {

    private const val LUNCH_REQUEST_CODE = 1001
    private const val DINNER_REQUEST_CODE = 1002

    /** Planifie les deux rappels quotidiens (déjeuner 12h30 et dîner 19h30). */
    fun scheduleDailyReminders(context: Context) {
        scheduleReminder(
            context = context,
            requestCode = LUNCH_REQUEST_CODE,
            hourOfDay = 12,
            minute = 30,
            title = context.getString(R.string.notif_meal_lunch_title),
            message = context.getString(R.string.notif_meal_lunch_msg)
        )
        scheduleReminder(
            context = context,
            requestCode = DINNER_REQUEST_CODE,
            hourOfDay = 19,
            minute = 30,
            title = context.getString(R.string.notif_meal_dinner_title),
            message = context.getString(R.string.notif_meal_dinner_msg)
        )
    }

    /** Annule tous les rappels de repas programmés. */
    fun cancelDailyReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        listOf(LUNCH_REQUEST_CODE, DINNER_REQUEST_CODE).forEach { code ->
            val intent = Intent(context, MealReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
        }
    }

    /** Configure une alarme quotidienne répétitive via AlarmManager pour une heure donnée. */
    private fun scheduleReminder(
        context: Context,
        requestCode: Int,
        hourOfDay: Int,
        minute: Int,
        title: String,
        message: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, MealReminderReceiver::class.java).apply {
            putExtra(MealReminderReceiver.EXTRA_TITLE, title)
            putExtra(MealReminderReceiver.EXTRA_MESSAGE, message)
            putExtra(MealReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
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
            // Ignore si l'appareil bloque la planification d'alarme
        }
    }
}
