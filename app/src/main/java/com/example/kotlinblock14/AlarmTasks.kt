package com.example.kotlinblock14

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val REMINDER_PREFS = "reminder_prefs"
private const val KEY_ENABLED = "enabled"
private const val KEY_NEXT_TIME = "next_time"
private const val REMINDER_CHANNEL_ID = "tablet_reminder_channel"
private const val REMINDER_NOTIFICATION_ID = 3001
private const val REMINDER_REQUEST_CODE = 3011

object TabletReminderManager {
    fun isEnabled(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_ENABLED, false)
    }

    fun getNextTriggerTime(context: Context): Long {
        return prefs(context).getLong(KEY_NEXT_TIME, 0L)
    }

    fun enableReminder(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                return false
            }
        }

        val nextTime = calculateNextReminderTime()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTime,
            reminderPendingIntent(context)
        )
        prefs(context).edit()
            .putBoolean(KEY_ENABLED, true)
            .putLong(KEY_NEXT_TIME, nextTime)
            .apply()
        return true
    }

    fun disableReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(reminderPendingIntent(context))
        prefs(context).edit()
            .putBoolean(KEY_ENABLED, false)
            .putLong(KEY_NEXT_TIME, 0L)
            .apply()
    }

    fun rescheduleAfterTrigger(context: Context) {
        if (isEnabled(context)) {
            enableReminder(context)
        }
    }

    fun nextReminderLabel(context: Context): String {
        val nextTime = getNextTriggerTime(context)
        if (nextTime == 0L) return "Следующее напоминание: выключено"
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = nextTime }
        val dayLabel = if (
            now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
        ) {
            "сегодня"
        } else {
            "завтра"
        }
        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nextTime))
        return "Следующее напоминание: $dayLabel в $timeText"
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Tablet reminder",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
    }

    fun showReminderNotification(context: Context) {
        ensureNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Напоминание о таблетке")
            .setContentText("Время принять таблетку!")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Время принять таблетку!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .build()
        manager.notify(REMINDER_NOTIFICATION_ID, notification)
    }

    private fun calculateNextReminderTime(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(REMINDER_PREFS, Context.MODE_PRIVATE)
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        TabletReminderManager.showReminderNotification(context)
        TabletReminderManager.rescheduleAfterTrigger(context)
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED &&
            TabletReminderManager.isEnabled(context)
        ) {
            TabletReminderManager.enableReminder(context)
        }
    }
}
