package com.example.piluli

import com.example.piluli.data.SettingsValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsValidatorTest {

    @Test
    fun validate_acceptsValidActiveSettings() {
        val (settings, errors) = SettingsValidator.validate(
            pillCountText = "21",
            currentPillText = "5",
            breakDaysText = "7",
            isOnBreak = false,
            currentBreakDayText = "1",
            hour = 9,
            minute = 30,
            snoozeMinutesText = "15"
        )

        assertFalse(errors.hasErrors)
        assertNotNull(settings)
        assertEquals(21, settings?.pillCount)
        assertEquals(5, settings?.currentPill)
        assertEquals(7, settings?.breakDays)
        assertEquals(0, settings?.currentBreakDay)
        assertEquals(9, settings?.reminderHour)
        assertEquals(30, settings?.reminderMinute)
        assertEquals(15, settings?.snoozeMinutes)
    }

    @Test
    fun validate_acceptsValidBreakSettings() {
        val (settings, errors) = SettingsValidator.validate(
            pillCountText = "21",
            currentPillText = "1",
            breakDaysText = "7",
            isOnBreak = true,
            currentBreakDayText = "3",
            hour = 20,
            minute = 0,
            snoozeMinutesText = "30"
        )

        assertFalse(errors.hasErrors)
        assertNotNull(settings)
        assertEquals(21, settings?.currentPill)
        assertEquals(3, settings?.currentBreakDay)
        assertTrue(settings?.isOnBreak == true)
    }

    @Test
    fun validate_rejectsOutOfRangeFields() {
        val (settings, errors) = SettingsValidator.validate(
            pillCountText = "0",
            currentPillText = "0",
            breakDaysText = "40",
            isOnBreak = true,
            currentBreakDayText = "0",
            hour = 24,
            minute = 61,
            snoozeMinutesText = "0"
        )

        assertNull(settings)
        assertTrue(errors.hasErrors)
        assertNotNull(errors.pillCount)
        assertNotNull(errors.currentPill)
        assertNotNull(errors.breakDays)
        assertNotNull(errors.currentBreakDay)
        assertNotNull(errors.time)
        assertNotNull(errors.snoozeMinutes)
    }

    @Test
    fun validate_rejectsCurrentPillGreaterThanPackSize() {
        val (settings, errors) = SettingsValidator.validate(
            pillCountText = "21",
            currentPillText = "22",
            breakDaysText = "7",
            isOnBreak = false,
            currentBreakDayText = "1",
            hour = 9,
            minute = 0,
            snoozeMinutesText = "15"
        )

        assertNull(settings)
        assertNotNull(errors.currentPill)
        assertNull(errors.pillCount)
    }
}
