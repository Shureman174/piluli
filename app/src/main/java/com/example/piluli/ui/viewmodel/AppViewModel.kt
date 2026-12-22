package com.example.piluli.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.piluli.data.DataStoreManager
import com.example.piluli.data.PillSettings
import com.example.piluli.reminder.NotificationHelper
import com.example.piluli.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(
        val settings: PillSettings,
        val isEditingSettings: Boolean = false
    ) : MainUiState
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val isEditingSettings = MutableStateFlow(false)

    val uiState: StateFlow<MainUiState> = combine(
        DataStoreManager.getSettingsFlow(application),
        isEditingSettings
    ) { settings, editing ->
        MainUiState.Ready(
            settings = settings,
            isEditingSettings = editing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState.Loading
    )

    fun openSettings() {
        isEditingSettings.value = true
    }

    fun closeSettings() {
        isEditingSettings.value = false
    }

    fun saveSettings(settings: PillSettings) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val saved = settings.copy(isFirstRun = false)
            DataStoreManager.saveSettings(app, saved)
            ReminderScheduler.cancelSnooze(app)
            if (saved.notificationsEnabled && !saved.isPackCompleted) {
                ReminderScheduler.scheduleReminder(
                    context = app,
                    hour = saved.reminderHour,
                    minute = saved.reminderMinute
                )
            } else {
                ReminderScheduler.cancelReminder(app)
                NotificationHelper.cancelNotification(app)
            }
            isEditingSettings.value = false
        }
    }

    fun confirmToday() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val todayIso = LocalDate.now().toString()
            val updated = DataStoreManager.advanceCycle(app, todayIso)
            NotificationHelper.cancelNotification(app)
            ReminderScheduler.cancelSnooze(app)
            if (updated.isPackCompleted || !updated.notificationsEnabled) {
                ReminderScheduler.cancelReminder(app)
            } else {
                ReminderScheduler.scheduleReminder(
                    context = app,
                    hour = updated.reminderHour,
                    minute = updated.reminderMinute,
                    forceNextDay = true
                )
            }
        }
    }

    fun startNewPack() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val updated = DataStoreManager.startNewPack(app)
            NotificationHelper.cancelNotification(app)
            ReminderScheduler.cancelSnooze(app)
            if (updated.notificationsEnabled) {
                ReminderScheduler.scheduleReminder(
                    context = app,
                    hour = updated.reminderHour,
                    minute = updated.reminderMinute
                )
            }
        }
    }
}