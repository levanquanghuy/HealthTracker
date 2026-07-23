package com.fpt.healthtracker.feature.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAll() {
        REMINDER_TIMES.forEach { reminder ->
            schedule(reminder)
        }
    }

    fun cancelAll() {
        REMINDER_TIMES.forEach { reminder ->
            alarmManager.cancel(createPendingIntent(reminder))
        }
    }

    private fun schedule(reminder: ReminderTime) {
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            nextTriggerTime(reminder.hour),
            AlarmManager.INTERVAL_DAY,
            createPendingIntent(reminder)
        )
    }

    private fun createPendingIntent(
        reminder: ReminderTime
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(EXTRA_REMINDER_TYPE, reminder.type)

        return PendingIntent.getBroadcast(
            context,
            reminder.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun nextTriggerTime(hour: Int): Long {
        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (!trigger.after(now)) {
            trigger.add(Calendar.DAY_OF_YEAR, 1)
        }

        return trigger.timeInMillis
    }

    private data class ReminderTime(
        val requestCode: Int,
        val hour: Int,
        val type: String
    )

    companion object {
        const val EXTRA_REMINDER_TYPE = "reminder_type"
        const val TYPE_MORNING = "morning"
        const val TYPE_NOON = "noon"
        const val TYPE_EVENING = "evening"

        private val REMINDER_TIMES = listOf(
            ReminderTime(7, 7, TYPE_MORNING),
            ReminderTime(12, 12, TYPE_NOON),
            ReminderTime(19, 19, TYPE_EVENING)
        )
    }
}
