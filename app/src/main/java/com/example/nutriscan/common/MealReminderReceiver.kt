package com.example.nutriscan.common

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.nutriscan.MainActivity
import com.example.nutriscan.R

/**
 * Récepteur déclenchant les notifications locales de rappel de repas configurées dans le profil.
 */
class MealReminderReceiver : BroadcastReceiver() {

    /** Affiche la notification de rappel si la permission est accordée. */
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)

        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)
        val defaultLunchTitle = context.getString(R.string.notif_meal_lunch_title)
        val defaultDinnerTitle = context.getString(R.string.notif_meal_dinner_title)
        val title = when (notificationId) {
            1002 -> intent.getStringExtra(EXTRA_TITLE) ?: defaultDinnerTitle
            else -> intent.getStringExtra(EXTRA_TITLE) ?: defaultLunchTitle
        }
        val message = when (notificationId) {
            1002 -> intent.getStringExtra(EXTRA_MESSAGE) ?: context.getString(R.string.notif_meal_dinner_msg)
            else -> intent.getStringExtra(EXTRA_MESSAGE) ?: context.getString(R.string.notif_meal_lunch_msg)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission refusée par l'utilisateur
        }
    }

    /** Crée le canal de notification sous Android 8+ s'il n'existe pas encore. */
    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_meal_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notif_channel_meal_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "nutriscan_meal_reminders"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
