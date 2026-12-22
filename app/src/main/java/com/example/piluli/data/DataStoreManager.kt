package com.example.piluli.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Расширение для Context — должно быть ОДНО в проекте
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pill_settings")

object DataStoreManager {
    val PILL_COUNT = intPreferencesKey("pill_count")
    val CURRENT_PILL = intPreferencesKey("current_pill")
    val BREAK_DAYS = intPreferencesKey("break_days")
    val CURRENT_BREAK_DAY = intPreferencesKey("current_break_day")
    val REMINDER_HOUR = intPreferencesKey("reminder_hour")
    val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    val SNOOZE_MINUTES = intPreferencesKey("snooze_minutes")
    val IS_LOOP = booleanPreferencesKey("is_loop")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val IS_FIRST_RUN = booleanPreferencesKey("is_first_run")
    val IS_PACK_COMPLETED = booleanPreferencesKey("is_pack_completed")
    val LAST_TAKEN_DATE = stringPreferencesKey("last_taken_date")

    private fun Preferences.toPillSettings(): PillSettings = PillSettings(
        pillCount = this[PILL_COUNT] ?: PillSettings.DEFAULT_PILL_COUNT,
        currentPill = this[CURRENT_PILL] ?: PillSettings.DEFAULT_CURRENT_PILL,
        breakDays = this[BREAK_DAYS] ?: PillSettings.DEFAULT_BREAK_DAYS,
        currentBreakDay = this[CURRENT_BREAK_DAY] ?: 0,
        reminderHour = this[REMINDER_HOUR] ?: PillSettings.DEFAULT_HOUR,
        reminderMinute = this[REMINDER_MINUTE] ?: PillSettings.DEFAULT_MINUTE,
        snoozeMinutes = this[SNOOZE_MINUTES] ?: PillSettings.DEFAULT_SNOOZE_MINUTES,
        isLoop = this[IS_LOOP] ?: true,
        notificationsEnabled = this[NOTIFICATIONS_ENABLED] ?: true,
        isFirstRun = this[IS_FIRST_RUN] ?: true,
        isPackCompleted = this[IS_PACK_COMPLETED] ?: false,
        lastTakenDate = this[LAST_TAKEN_DATE]
    )

    fun getSettingsFlow(context: Context): Flow<PillSettings> =
        context.dataStore.data.map { prefs -> prefs.toPillSettings() }

    suspend fun getSettings(context: Context): PillSettings =
        context.dataStore.data.first().toPillSettings()

    suspend fun saveSettings(context: Context, settings: PillSettings) {
        context.dataStore.edit { prefs ->
            prefs[PILL_COUNT] = settings.pillCount
            prefs[CURRENT_PILL] = settings.currentPill
            prefs[BREAK_DAYS] = settings.breakDays
            prefs[CURRENT_BREAK_DAY] = settings.currentBreakDay
            prefs[REMINDER_HOUR] = settings.reminderHour
            prefs[REMINDER_MINUTE] = settings.reminderMinute
            prefs[SNOOZE_MINUTES] = settings.snoozeMinutes
            prefs[IS_LOOP] = settings.isLoop
            prefs[NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[IS_FIRST_RUN] = settings.isFirstRun
            prefs[IS_PACK_COMPLETED] = settings.isPackCompleted
            if (settings.lastTakenDate != null) {
                prefs[LAST_TAKEN_DATE] = settings.lastTakenDate
            } else {
                prefs.remove(LAST_TAKEN_DATE)
            }
        }
    }

    suspend fun advanceCycle(context: Context, todayIso: String): PillSettings {
        var updated = PillSettings()
        context.dataStore.edit { prefs ->
            val current = prefs.toPillSettings()
            val next = if (current.isTakenToday(todayIso)) {
                current
            } else {
                PillCycleLogic.advanceCycle(current, todayIso)
            }
            updated = next
            prefs[CURRENT_PILL] = next.currentPill
            prefs[CURRENT_BREAK_DAY] = next.currentBreakDay
            prefs[IS_PACK_COMPLETED] = next.isPackCompleted
            val nextDate = next.lastTakenDate
            if (nextDate != null) {
                prefs[LAST_TAKEN_DATE] = nextDate
            } else {
                prefs.remove(LAST_TAKEN_DATE)
            }
        }
        return updated
    }

    suspend fun startNewPack(context: Context): PillSettings {
        var updated = PillSettings()
        context.dataStore.edit { prefs ->
            updated = PillCycleLogic.startNewPack(prefs.toPillSettings())
            prefs[CURRENT_PILL] = updated.currentPill
            prefs[CURRENT_BREAK_DAY] = updated.currentBreakDay
            prefs[IS_PACK_COMPLETED] = updated.isPackCompleted
            prefs.remove(LAST_TAKEN_DATE)
        }
        return updated
    }
}