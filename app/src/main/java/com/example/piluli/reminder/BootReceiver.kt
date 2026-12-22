package com.example.piluli.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.piluli.data.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = DataStoreManager.getSettings(appContext)
                if (!settings.isFirstRun && settings.notificationsEnabled && !settings.isPackCompleted) {
                    ReminderScheduler.scheduleReminder(
                        appContext,
                        settings.reminderHour,
                        settings.reminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
