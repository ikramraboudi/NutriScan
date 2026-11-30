package com.example.nutriscan.data.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.nutriscan.MainActivity
import com.example.nutriscan.R
import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.dao.HydrationDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.domain.use_cases.BuildReminderPlanUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Récepteur local gérant les notifications de marche (adaptées au niveau d'activité)
 * et d'hydratation (selon l'eau bue aujourd'hui par l'utilisateur actif) sur des canaux distincts.
 */
@AndroidEntryPoint
class NutriReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var sessionDao: SessionDao

    @Inject
    lateinit var nutritionGoalDao: NutritionGoalDao

    @Inject
    lateinit var hydrationDao: HydrationDao

    /** Lit l'état réel de l'utilisateur actif dans Room et affiche le rappel marche ou eau adapté. */
    override fun onReceive(context: Context, intent: Intent) {
        if (!hasNotificationPermission(context)) return

        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 2001)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID
                val goal = nutritionGoalDao.getGoal(userId)
                val lang = goal?.languageCode ?: "fr"
                val res = createLocalizedResources(context, lang)

                when (category) {
                    CATEGORY_WALK -> {
                        if (goal?.walkRemindersEnabled == false) return@launch
                        val activityCode = goal?.activityLevel ?: "MODERATE"
                        val walkConfig = BuildReminderPlanUseCase().buildWalkConfig(activityCode)
                        val activityLabel = localizedActivityName(res, walkConfig.normalizedActivityLevel)
                        val title = res.getString(R.string.notif_walk_title, activityLabel)
                        val message = localizedWalkMessage(
                            res = res,
                            normalizedActivity = walkConfig.normalizedActivityLevel,
                            durationMinutes = walkConfig.durationMinutes,
                            targetSteps = walkConfig.targetSteps
                        )
                        ensureChannel(
                            context = context,
                            channelId = CHANNEL_WALK_ID,
                            name = res.getString(R.string.notif_channel_walk_name),
                            descriptionText = res.getString(R.string.notif_channel_walk_desc)
                        )
                        postNotification(context, CHANNEL_WALK_ID, notificationId, title, message)
                    }
                    CATEGORY_WATER -> {
                        if (goal?.waterRemindersEnabled == false) return@launch
                        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        val consumedMl = hydrationDao.getHydration(userId, today)?.waterMl ?: 0
                        val waterConfig = BuildReminderPlanUseCase().buildWaterConfig(consumedMl)
                        if (waterConfig.isGoalReached) return@launch

                        val title = res.getString(R.string.notif_water_title)
                        val message = res.getString(
                            R.string.notif_water_msg,
                            waterConfig.remainingMl,
                            waterConfig.dailyGoalMl
                        )
                        ensureChannel(
                            context = context,
                            channelId = CHANNEL_WATER_ID,
                            name = res.getString(R.string.notif_channel_water_name),
                            descriptionText = res.getString(R.string.notif_channel_water_desc)
                        )
                        postNotification(context, CHANNEL_WATER_ID, notificationId, title, message)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    /** Vérifie que la permission POST_NOTIFICATIONS est accordée (Android 13+). */
    private fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    /** Crée un Resources configuré dans la langue choisie par l'utilisateur. */
    private fun createLocalizedResources(context: Context, languageCode: String): Resources {
        val locale = Locale(languageCode.ifBlank { "fr" })
        val config = Configuration(context.resources.configuration).apply {
            setLocale(locale)
        }
        return context.createConfigurationContext(config).resources
    }

    /** Retourne le libellé localisé du niveau d'activité physique. */
    private fun localizedActivityName(res: Resources, normalizedActivity: String): String {
        return when (normalizedActivity) {
            "SEDENTARY" -> res.getString(R.string.activity_sedentary)
            "LIGHT" -> res.getString(R.string.activity_light)
            "MODERATE" -> res.getString(R.string.activity_moderate)
            "VERY_ACTIVE" -> res.getString(R.string.activity_very_active)
            else -> res.getString(R.string.activity_extra_active)
        }
    }

    /** Retourne le message de rappel de marche adapté au niveau d'activité. */
    private fun localizedWalkMessage(
        res: Resources,
        normalizedActivity: String,
        durationMinutes: Int,
        targetSteps: Int
    ): String {
        val stringRes = when (normalizedActivity) {
            "SEDENTARY" -> R.string.notif_walk_msg_sedentary
            "LIGHT" -> R.string.notif_walk_msg_light
            "MODERATE" -> R.string.notif_walk_msg_moderate
            "VERY_ACTIVE" -> R.string.notif_walk_msg_very_active
            else -> R.string.notif_walk_msg_extra_active
        }
        return res.getString(stringRes, durationMinutes, targetSteps)
    }

    /** Crée le canal Android 8+ dédié au type de rappel s'il n'existe pas encore. */
    private fun ensureChannel(
        context: Context,
        channelId: String,
        name: String,
        descriptionText: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(channelId)
            if (existing == null) {
                val channel = NotificationChannel(
                    channelId,
                    name,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = descriptionText
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    /** Construit et publie la notification système avec ouverture de MainActivity au clic. */
    private fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        message: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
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
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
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

    companion object {
        const val CHANNEL_WALK_ID = "nutriscan_walk_reminders"
        const val CHANNEL_WATER_ID = "nutriscan_water_reminders"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val CATEGORY_WALK = "WALK"
        const val CATEGORY_WATER = "WATER"
    }
}
