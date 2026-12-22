package com.example.piluli.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.example.piluli.MainActivity
import com.example.piluli.R
import com.example.piluli.data.PillSettings

object NotificationHelper {
    const val CHANNEL_ID = "pill_reminder_channel"
    const val SNOOZE_INFO_CHANNEL_ID = "pill_snooze_info_channel"
    const val NOTIFICATION_ID = 1
    const val SNOOZE_INFO_NOTIFICATION_ID = 2
    const val KEY_SNOOZE_MINUTES = "key_snooze_minutes"

    private const val REQUEST_CODE_OPEN = 0
    private const val REQUEST_CODE_TAKE = 201
    private const val REQUEST_CODE_POSTPONE = 202
    private const val REQUEST_CODE_POSTPONE_CUSTOM = 203

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }

        val infoChannel = NotificationChannel(
            SNOOZE_INFO_CHANNEL_ID,
            context.getString(R.string.snooze_info_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.snooze_info_channel_description)
            setShowBadge(false)
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(infoChannel)
    }

    fun showNotification(context: Context, settings: PillSettings) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val takeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TAKE
        }
        val takePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TAKE,
            takeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val postponeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_POSTPONE
        }
        val postponePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_POSTPONE,
            postponeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteInput = RemoteInput.Builder(KEY_SNOOZE_MINUTES)
            .setLabel(context.getString(R.string.notification_snooze_input_hint))
            .setChoices(arrayOf("5", "10", "15", "30", "60"))
            .build()

        val customPostponeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_POSTPONE_CUSTOM
        }
        val customPostponePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_POSTPONE_CUSTOM,
            customPostponeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val customSnoozeAction = NotificationCompat.Action.Builder(
            0,
            context.getString(R.string.notification_action_snooze_custom),
            customPostponePendingIntent
        )
            .addRemoteInput(remoteInput)
            .setAllowGeneratedReplies(false)
            .build()

        val title: String
        val text: String
        val takeLabel: String
        if (settings.isOnBreak) {
            title = context.getString(
                R.string.notification_break_title,
                settings.currentBreakDay,
                settings.breakDays
            )
            text = context.getString(R.string.notification_break_text)
            takeLabel = context.getString(R.string.notification_action_mark_break)
        } else {
            title = context.getString(R.string.notification_pill_title, settings.currentPill)
            text = context.getString(R.string.notification_pill_text, settings.pillCount)
            takeLabel = context.getString(R.string.notification_action_take)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .addAction(0, takeLabel, takePendingIntent)
            .addAction(
                0,
                context.getString(R.string.notification_action_snooze, settings.snoozeMinutes),
                postponePendingIntent
            )
            .addAction(customSnoozeAction)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun showSnoozedConfirmation(context: Context, minutes: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID)

        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, SNOOZE_INFO_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill_notification)
            .setContentTitle(context.getString(R.string.notification_snoozed_title, minutes))
            .setContentText(context.getString(R.string.notification_snoozed_text))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setTimeoutAfter(5_000L)
            .build()

        manager.notify(SNOOZE_INFO_NOTIFICATION_ID, notification)
    }

    fun cancelNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID)
        manager.cancel(SNOOZE_INFO_NOTIFICATION_ID)
    }
}