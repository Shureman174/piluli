package com.example.piluli

import com.example.piluli.data.PillCycleLogic
import com.example.piluli.data.PillSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PillCycleLogicTest {

    @Test
    fun advanceCycle_incrementsPillWithinPack() {
        val initial = PillSettings(pillCount = 21, currentPill = 5, breakDays = 7)
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(6, next.currentPill)
        assertEquals(0, next.currentBreakDay)
        assertFalse(next.isOnBreak)
        assertFalse(next.isPackCompleted)
        assertEquals("2026-12-22", next.lastTakenDate)
    }

    @Test
    fun advanceCycle_entersBreakAfterLastPillWhenBreakDaysPositive() {
        val initial = PillSettings(pillCount = 21, currentPill = 21, breakDays = 7, isLoop = true)
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(21, next.currentPill)
        assertEquals(1, next.currentBreakDay)
        assertTrue(next.isOnBreak)
        assertFalse(next.isPackCompleted)
    }

    @Test
    fun advanceCycle_incrementsBreakDay() {
        val initial = PillSettings(pillCount = 21, currentPill = 21, breakDays = 7, currentBreakDay = 3)
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(4, next.currentBreakDay)
        assertTrue(next.isOnBreak)
        assertFalse(next.isPackCompleted)
    }

    @Test
    fun advanceCycle_startsNewPackAfterLastBreakDayWhenLoopEnabled() {
        val initial = PillSettings(
            pillCount = 21,
            currentPill = 21,
            breakDays = 7,
            currentBreakDay = 7,
            isLoop = true
        )
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(1, next.currentPill)
        assertEquals(0, next.currentBreakDay)
        assertFalse(next.isOnBreak)
        assertFalse(next.isPackCompleted)
    }

    @Test
    fun advanceCycle_completesPackAfterLastBreakDayWhenLoopDisabled() {
        val initial = PillSettings(
            pillCount = 21,
            currentPill = 21,
            breakDays = 7,
            currentBreakDay = 7,
            isLoop = false
        )
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(0, next.currentBreakDay)
        assertFalse(next.isOnBreak)
        assertTrue(next.isPackCompleted)
    }

    @Test
    fun advanceCycle_loopsDirectlyWhenNoBreak() {
        val initial = PillSettings(pillCount = 28, currentPill = 28, breakDays = 0, isLoop = true)
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(1, next.currentPill)
        assertEquals(0, next.currentBreakDay)
        assertFalse(next.isPackCompleted)
    }

    @Test
    fun advanceCycle_completesDirectlyWhenNoBreakAndNoLoop() {
        val initial = PillSettings(pillCount = 28, currentPill = 28, breakDays = 0, isLoop = false)
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(28, next.currentPill)
        assertEquals(0, next.currentBreakDay)
        assertTrue(next.isPackCompleted)
    }

    @Test
    fun advanceCycle_doesNothingWhenAlreadyCompleted() {
        val initial = PillSettings(
            pillCount = 21,
            currentPill = 21,
            breakDays = 0,
            isLoop = false,
            isPackCompleted = true,
            lastTakenDate = "2026-12-21"
        )
        val next = PillCycleLogic.advanceCycle(initial, "2026-12-22")

        assertEquals(initial, next)
    }

    @Test
    fun startNewPack_resetsCycleAndLastTakenDate() {
        val initial = PillSettings(
            pillCount = 21,
            currentPill = 21,
            breakDays = 7,
            currentBreakDay = 5,
            isPackCompleted = true,
            lastTakenDate = "2026-12-22"
        )
        val reset = PillCycleLogic.startNewPack(initial)

        assertEquals(1, reset.currentPill)
        assertEquals(0, reset.currentBreakDay)
        assertFalse(reset.isPackCompleted)
        assertNull(reset.lastTakenDate)
    }
}
