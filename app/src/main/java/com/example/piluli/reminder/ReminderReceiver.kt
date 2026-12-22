package com.example.piluli.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.example.piluli.data.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SHOW_REMINDER = "com.example.piluli.ACTION_SHOW_REMINDER"
        const val ACTION_SHOW_SNOOZE = "com.example.piluli.ACTION_SHOW_SNOOZE"
        const val ACTION_TAKE = "com.example.piluli.ACTION_TAKE"
        const val ACTION_POSTPONE = "com.example.piluli.ACTION_POSTPONE"
        const val ACTION_POSTPONE_CUSTOM = "com.example.piluli.ACTION_POSTPONE_CUSTOM"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val action = intent.action
        val customMinutesText = RemoteInput.getResultsFromIntent(intent)
            ?.getCharSequence(NotificationHelper.KEY_SNOOZE_MINUTES)
            ?.toString()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val todayIso = LocalDate.now().toString()
                when (action) {
                    ACTION_TAKE -> {
                        val updated = DataStoreManager.advanceCycle(appContext, todayIso)
                        NotificationHelper.cancelNotification(appContext)
                        ReminderScheduler.cancelSnooze(appContext)

                        if (updated.notificationsEnabled && !updated.isPackCompleted) {
                            ReminderScheduler.scheduleReminder(
                                appContext,
                                updated.reminderHour,
                                updated.reminderMinute,
                                forceNextDay = true
                            )
                        } else {
                            ReminderScheduler.cancelReminder(appContext)
                        }
                    }

                    ACTION_POSTPONE -> {
                        val settings = DataStoreManager.getSettings(appContext)
                        val minutes = settings.snoozeMinutes
                        ReminderScheduler.scheduleSnooze(appContext, minutes)
                        NotificationHelper.showSnoozedConfirmation(appContext, minutes)
                    }

                    ACTION_POSTPONE_CUSTOM -> {
                        val settings = DataStoreManager.getSettings(appContext)
                        val minutes = ReminderScheduler.parseSnoozeMinutes(
                            rawInput = customMinutesText,
                            fallback = settings.snoozeMinutes
                        )
                        ReminderScheduler.scheduleSnooze(appContext, minutes)
                        NotificationHelper.showSnoozedConfirmation(appContext, minutes)
                    }

                    ACTION_SHOW_SNOOZE -> {
                        val settings = DataStoreManager.getSettings(appContext)
                        if (settings.notificationsEnabled && !settings.isFirstRun && !settings.isPackCompleted) {
                            if (!settings.isTakenToday(todayIso)) {
                                NotificationHelper.showNotification(appContext, settings)
                            }
                        }
                    }

                    else -> {
                        // ACTION_SHOW_REMINDER или системный вызов будильника по умолчанию
                        val settings = DataStoreManager.getSettings(appContext)
                        if (!settings.notificationsEnabled || settings.isFirstRun || settings.isPackCompleted) {
                            ReminderScheduler.cancelReminder(appContext)
                            return@launch
                        }

                        // Сразу перепланируем на следующий день, чтобы цепочка не прерывалась
                        ReminderScheduler.scheduleReminder(
                            appContext,
                            settings.reminderHour,
                            settings.reminderMinute,
                            forceNextDay = true
                        )

                        if (!settings.isTakenToday(todayIso)) {
                            NotificationHelper.showNotification(appContext, settings)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}