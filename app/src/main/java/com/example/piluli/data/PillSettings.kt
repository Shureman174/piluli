package com.example.piluli.data

data class PillSettings(
    val pillCount: Int = DEFAULT_PILL_COUNT,
    val currentPill: Int = DEFAULT_CURRENT_PILL,
    val breakDays: Int = DEFAULT_BREAK_DAYS,
    val currentBreakDay: Int = 0,
    val reminderHour: Int = DEFAULT_HOUR,
    val reminderMinute: Int = DEFAULT_MINUTE,
    val snoozeMinutes: Int = DEFAULT_SNOOZE_MINUTES,
    val isLoop: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val isFirstRun: Boolean = true,
    val isPackCompleted: Boolean = false,
    val lastTakenDate: String? = null
) {
    val isOnBreak: Boolean
        get() = !isPackCompleted && breakDays > 0 && currentBreakDay in 1..breakDays

    fun isTakenToday(todayIso: String): Boolean = lastTakenDate == todayIso

    companion object {
        const val DEFAULT_PILL_COUNT = 21
        const val DEFAULT_CURRENT_PILL = 1
        const val DEFAULT_BREAK_DAYS = 7
        const val DEFAULT_HOUR = 9
        const val DEFAULT_MINUTE = 0
        const val DEFAULT_SNOOZE_MINUTES = 15

        const val MIN_PILL_COUNT = 1
        const val MAX_PILL_COUNT = 100
        const val MIN_BREAK_DAYS = 0
        const val MAX_BREAK_DAYS = 31
        const val MIN_SNOOZE_MINUTES = 1
        const val MAX_SNOOZE_MINUTES = 180
    }
}

object PillCycleLogic {
    /**
     * Переводит цикл приёма на следующий день.
     * Поддерживает схему с перерывом (например, 21 + 7) и без перерыва (breakDays = 0).
     */
    fun advanceCycle(settings: PillSettings, todayIso: String): PillSettings {
        if (settings.isPackCompleted) {
            return settings
        }

        return if (settings.isOnBreak) {
            if (settings.currentBreakDay < settings.breakDays) {
                settings.copy(
                    currentBreakDay = settings.currentBreakDay + 1,
                    lastTakenDate = todayIso
                )
            } else if (settings.isLoop) {
                settings.copy(
                    currentPill = 1,
                    currentBreakDay = 0,
                    isPackCompleted = false,
                    lastTakenDate = todayIso
                )
            } else {
                settings.copy(
                    currentBreakDay = 0,
                    isPackCompleted = true,
                    lastTakenDate = todayIso
                )
            }
        } else {
            val safeCurrent = settings.currentPill.coerceAtLeast(1)
            if (safeCurrent < settings.pillCount) {
                settings.copy(
                    currentPill = safeCurrent + 1,
                    currentBreakDay = 0,
                    lastTakenDate = todayIso
                )
            } else if (settings.breakDays > 0) {
                settings.copy(
                    currentPill = settings.pillCount,
                    currentBreakDay = 1,
                    isPackCompleted = false,
                    lastTakenDate = todayIso
                )
            } else if (settings.isLoop) {
                settings.copy(
                    currentPill = 1,
                    currentBreakDay = 0,
                    isPackCompleted = false,
                    lastTakenDate = todayIso
                )
            } else {
                settings.copy(
                    currentPill = settings.pillCount,
                    currentBreakDay = 0,
                    isPackCompleted = true,
                    lastTakenDate = todayIso
                )
            }
        }
    }

    fun startNewPack(settings: PillSettings): PillSettings = settings.copy(
        currentPill = 1,
        currentBreakDay = 0,
        isPackCompleted = false,
        lastTakenDate = null
    )
}

data class SettingsValidationErrors(
    val pillCount: String? = null,
    val currentPill: String? = null,
    val breakDays: String? = null,
    val currentBreakDay: String? = null,
    val time: String? = null,
    val snoozeMinutes: String? = null
) {
    val hasErrors: Boolean
        get() = listOf(
            pillCount,
            currentPill,
            breakDays,
            currentBreakDay,
            time,
            snoozeMinutes
        ).any { it != null }
}

object SettingsValidator {
    fun validate(
        pillCountText: String,
        currentPillText: String,
        breakDaysText: String,
        isOnBreak: Boolean,
        currentBreakDayText: String,
        hour: Int,
        minute: Int,
        snoozeMinutesText: String
    ): Pair<PillSettings?, SettingsValidationErrors> {
        val pillCount = pillCountText.trim().toIntOrNull()
        val currentPill = currentPillText.trim().toIntOrNull()
        val breakDays = breakDaysText.trim().toIntOrNull()
        val currentBreakDay = currentBreakDayText.trim().toIntOrNull()
        val snoozeMinutes = snoozeMinutesText.trim().toIntOrNull()

        val pillCountError = when {
            pillCount == null || pillCount !in PillSettings.MIN_PILL_COUNT..PillSettings.MAX_PILL_COUNT ->
                "Введите число от ${PillSettings.MIN_PILL_COUNT} до ${PillSettings.MAX_PILL_COUNT}"
            else -> null
        }

        val currentPillError = when {
            pillCount == null || pillCountError != null ->
                if (currentPill == null || currentPill < 1) "Введите корректный номер таблетки" else null
            currentPill == null || currentPill !in 1..pillCount ->
                "Введите число от 1 до $pillCount"
            else -> null
        }

        val breakDaysError = when {
            breakDays == null || breakDays !in PillSettings.MIN_BREAK_DAYS..PillSettings.MAX_BREAK_DAYS ->
                "Введите число от ${PillSettings.MIN_BREAK_DAYS} до ${PillSettings.MAX_BREAK_DAYS}"
            else -> null
        }

        val currentBreakDayError = when {
            !isOnBreak || breakDays == null || breakDays == 0 -> null
            currentBreakDay == null || currentBreakDay !in 1..breakDays ->
                "Введите число от 1 до $breakDays"
            else -> null
        }

        val timeError = when {
            hour !in 0..23 || minute !in 0..59 -> "Выберите корректное время (00:00–23:59)"
            else -> null
        }

        val snoozeError = when {
            snoozeMinutes == null || snoozeMinutes !in PillSettings.MIN_SNOOZE_MINUTES..PillSettings.MAX_SNOOZE_MINUTES ->
                "Введите число от ${PillSettings.MIN_SNOOZE_MINUTES} до ${PillSettings.MAX_SNOOZE_MINUTES} мин"
            else -> null
        }

        val errors = SettingsValidationErrors(
            pillCount = pillCountError,
            currentPill = currentPillError,
            breakDays = breakDaysError,
            currentBreakDay = currentBreakDayError,
            time = timeError,
            snoozeMinutes = snoozeError
        )

        if (errors.hasErrors) {
            return null to errors
        }

        val validBreakDays = breakDays!!
        val validCurrentBreakDay = if (isOnBreak && validBreakDays > 0) currentBreakDay!! else 0
        val settings = PillSettings(
            pillCount = pillCount!!,
            currentPill = if (validCurrentBreakDay > 0) pillCount else currentPill!!,
            breakDays = validBreakDays,
            currentBreakDay = validCurrentBreakDay,
            reminderHour = hour,
            reminderMinute = minute,
            snoozeMinutes = snoozeMinutes!!,
            isFirstRun = false,
            isPackCompleted = false
        )
        return settings to errors
    }
}
