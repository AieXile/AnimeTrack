package com.aiexile.animetrack.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.ZonedDateTime

class DailyUpdateReminderTest {
    private val morning = LocalTime.of(9, 0)
    private val reminder = DailyUpdateReminder(true, morning)
    private val atNine = ZonedDateTime.parse("2026-12-13T09:00:00+08:00[Asia/Shanghai]")

    @Test fun delayedExecutionDoesNotDriftOrSendYesterday() {
        assertFalse(reminder.isDue(atNine.minusNanos(1)))
        assertTrue(reminder.isDue(atNine))
        val late = atNine.plusHours(14)
        assertTrue(reminder.isDue(late))
        assertEquals(atNine.plusDays(1), reminder.nextTrigger(late))
        assertFalse(reminder.isDue(late.plusHours(1)))
        assertEquals(atNine.plusDays(1), reminder.nextTrigger(late.plusHours(1)))
    }

    @Test fun selectingPastTimeIsDifferentFromRecoveringAnExistingReminder() {
        val late = atNine.plusHours(2)
        val off = reminder.copy(enabled = false)
        assertFalse(off.isDue(late))
        val new = off.withSelection(true, morning, late)
        assertFalse(new.isDue(late))
        assertTrue(new.isDue(atNine.plusDays(1)))
        assertTrue(reminder.withSelection(true, morning, late).isDue(late))
        assertTrue(off.withSelection(true, morning, atNine.plusSeconds(59)).isDue(atNine.plusSeconds(59)))
    }

    @Test fun reschedulingAndClockRollbackCannotRepeatASentDay() {
        val sent = reminder.copy(sentDates = setOf(atNine.toLocalDate().toString()))
        val changed = sent.withSelection(true, LocalTime.NOON, atNine)
        assertFalse(changed.isDue(atNine.plusHours(5)))
        assertEquals(atNine.plusDays(1).plusHours(3), changed.nextTrigger(atNine.minusHours(1)))
        assertTrue(changed.isDue(atNine.plusDays(1).plusHours(3)))
    }

    @Test fun localTimeSurvivesTimezoneAndDaylightSavingChanges() {
        val before = ZonedDateTime.parse("2026-03-07T10:30:00-05:00[America/New_York]")
        assertEquals(ZonedDateTime.parse("2026-03-08T09:00:00-04:00[America/New_York]"),
            reminder.nextTrigger(before))
        val gap = reminder.copy(time = LocalTime.of(2, 30))
        assertEquals(LocalTime.of(3, 30), gap.nextTrigger(before).toLocalTime())
        val second = ZonedDateTime.parse("2026-11-01T01:15:00-05:00[America/New_York]")
        val overlap = reminder.copy(time = LocalTime.of(1, 30))
        assertTrue(overlap.isDue(second))
        assertEquals(second.toLocalDate().plusDays(1), overlap.nextTrigger(second).toLocalDate())
        assertEquals(morning, reminder.nextTrigger(atNine.withZoneSameInstant(before.zone)).toLocalTime())
    }
}
