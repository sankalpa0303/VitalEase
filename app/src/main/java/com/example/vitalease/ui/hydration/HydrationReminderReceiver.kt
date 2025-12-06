package com.example.vitalease.ui.hydration

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.vitalease.MainActivity
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager

class HydrationReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Show notification
        showNotification(context)
        // Reschedule next reminder based on current settings
        rescheduleNext(context)
    }

    private fun showNotification(context: Context) {
        val channelId = "hydration_reminders"
        val notificationId = 2001

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Reminders to drink water" }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPending)
            .setAutoCancel(true)
            .build()

        nm.notify(notificationId, notification)
    }

    private fun rescheduleNext(context: Context) {
        val prefs = SharedPrefManager(context)
        val settings = prefs.getHydrationSettings()
        if (!settings.reminderEnabled) return
        scheduleExactAlarm(context, settings.reminderInterval)
    }

    companion object {
        const val ACTION_REMINDER = "com.example.vitalease.HYDRATION_REMINDER"
        private const val REQUEST_CODE = 10101

        fun scheduleExactAlarm(context: Context, intervalMinutes: Int) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val triggerAt = System.currentTimeMillis() + intervalMinutes * 60_000L
            val pending = reminderPendingIntent(context)
            try {
                // On Android 12+ exact alarms require user permission
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    // Fallback to inexact alarm to avoid crash
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                }
            } catch (se: SecurityException) {
                // Final safety net: fallback to inexact if exact not allowed
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        }

        fun cancelAlarm(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(reminderPendingIntent(context))
        }

        private fun reminderPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, HydrationReminderReceiver::class.java).apply {
                action = ACTION_REMINDER
            }
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }
    }
}
