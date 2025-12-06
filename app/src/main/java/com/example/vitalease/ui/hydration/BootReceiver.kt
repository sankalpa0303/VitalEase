package com.example.vitalease.ui.hydration

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.vitalease.utils.SharedPrefManager

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = SharedPrefManager(context)
            val settings = prefs.getHydrationSettings()
            if (settings.reminderEnabled) {
                HydrationReminderReceiver.scheduleExactAlarm(context, settings.reminderInterval)
            }
        }
    }
}
