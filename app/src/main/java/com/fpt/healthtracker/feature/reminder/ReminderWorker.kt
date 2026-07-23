package com.fpt.healthtracker.feature.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.fpt.healthtracker.MainActivity
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.settings.data.local.datastore.UserPreferencesDataStore
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val applicationContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                showReminder(applicationContext, intent)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun showReminder(context: Context, intent: Intent) {
        val preferences =
            UserPreferencesDataStore.readPreferences(context)
        if (!preferences.remindersEnabled) return
        val notificationContext = localizedContext(
            context,
            preferences.language.languageTag
        )

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        createChannel(notificationManager, notificationContext)

        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val reminderType = intent.getStringExtra(
            ReminderScheduler.EXTRA_REMINDER_TYPE
        )
        val messageRes = when (reminderType) {
            ReminderScheduler.TYPE_MORNING ->
                R.string.reminder_morning_message
            ReminderScheduler.TYPE_NOON ->
                R.string.reminder_noon_message
            else ->
                R.string.reminder_evening_message
        }

        val notification = NotificationCompat.Builder(
            notificationContext,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(
                notificationContext.getString(R.string.reminder_title)
            )
            .setContentText(notificationContext.getString(messageRes))
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(
            reminderType?.hashCode() ?: 1,
            notification
        )
    }

    private fun localizedContext(
        context: Context,
        languageTag: String
    ): Context {
        val locale = Locale.forLanguageTag(languageTag)
        val configuration = Configuration(
            context.resources.configuration
        )
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }

    private fun createChannel(
        manager: NotificationManager,
        context: Context
    ) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "diary_reminders"
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val applicationContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val preferences = UserPreferencesDataStore
                    .readPreferences(applicationContext)
                if (preferences.remindersEnabled) {
                    ReminderScheduler(applicationContext).scheduleAll()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
