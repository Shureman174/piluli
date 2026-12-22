package com.example.piluli

import com.example.piluli.reminder.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {

    @Test
    fun calculateNextDailyTriggerMillis_keepsTodayWhenTimeIsInFuture() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 22, 8, 30, 15)
            set(Calendar.MILLISECOND, 500)
        }.timeInMillis

        val trigger = ReminderScheduler.calculateNextDailyTriggerMillis(
            hour = 9,
            minute = 0,
            nowMillis = now,
            forceNextDay = false
        )
        val result = Calendar.getInstance().apply { timeInMillis = trigger }

        assertEquals(22, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, result.get(Calendar.MINUTE))
        assertEquals(0, result.get(Calendar.SECOND))
        assertEquals(0, result.get(Calendar.MILLISECOND))
    }

    @Test
    fun calculateNextDailyTriggerMillis_movesToTomorrowWhenTimePassed() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 22, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val trigger = ReminderScheduler.calculateNextDailyTriggerMillis(
            hour = 9,
            minute = 0,
            nowMillis = now,
            forceNextDay = false
        )
        val result = Calendar.getInstance().apply { timeInMillis = trigger }

        assertEquals(23, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, result.get(Calendar.MINUTE))
    }

    @Test
    fun calculateNextDailyTriggerMillis_movesToTomorrowWhenForced() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 22, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val trigger = ReminderScheduler.calculateNextDailyTriggerMillis(
            hour = 9,
            minute = 0,
            nowMillis = now,
            forceNextDay = true
        )
        val result = Calendar.getInstance().apply { timeInMillis = trigger }

        assertEquals(23, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, result.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun parseSnoozeMinutes_parsesDigitsAndClampsAndFallsBack() {
        assertEquals(15, ReminderScheduler.parseSnoozeMinutes("15"))
        assertEquals(45, ReminderScheduler.parseSnoozeMinutes("45 мин"))
        assertEquals(1, ReminderScheduler.parseSnoozeMinutes("0"))
        assertEquals(180, ReminderScheduler.parseSnoozeMinutes("500"))
        assertEquals(15, ReminderScheduler.parseSnoozeMinutes("не число", fallback = 15))
        assertEquals(20, ReminderScheduler.parseSnoozeMinutes(null, fallback = 20))
    }
}
