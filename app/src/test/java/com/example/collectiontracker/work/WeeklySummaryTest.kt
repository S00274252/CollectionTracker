package com.example.collectiontracker.work

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/** Tests the scheduling maths and the notification text. */
class WeeklySummaryTest {

    // Fixed time zone, so tests give the same result on every computer
    private val utc = TimeZone.getTimeZone("UTC")
    private val hour = 60 * 60 * 1000L

    /** Builds a timestamp */
    private fun utcMillis(year: Int, month: Int, day: Int, hourOfDay: Int): Long =
        Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hourOfDay, 0)
        }.timeInMillis

    @Test
    fun fromWednesday_waitsUntilSundayEvening() {
        // Wed 9 Dec 2026, 12:00 -> Sun 13 Dec, 18:00 = 4 days 6 hours
        val now = utcMillis(2026, 12, 9, 12)
        assertEquals(102 * hour, millisUntilNextSundayEvening(now, utc))
    }

    @Test
    fun sundayMorning_runsSameEvening() {
        // Sun 13 Dec, 10:00 -> 18:00 the same day = 8 hours
        val now = utcMillis(2026, 12, 13, 10)
        assertEquals(8 * hour, millisUntilNextSundayEvening(now, utc))
    }

    @Test
    fun sundayAfterSix_waitsAWeek() {
        // Sun 13 Dec, 19:00 -> Sun 20 Dec, 18:00 = 7 days minus 1 hour
        val now = utcMillis(2026, 12, 13, 19)
        assertEquals(167 * hour, millisUntilNextSundayEvening(now, utc))
    }

    @Test
    fun exactlySixPm_waitsAWeek() {
        // Exactly 18:00 counts as "already passed" -> next week
        val now = utcMillis(2026, 12, 13, 18)
        assertEquals(168 * hour, millisUntilNextSundayEvening(now, utc))
    }

    @Test
    fun summaryText_emptyCollection() {
        val (title, text) = SummaryNotification.summaryText(itemCount = 0, totalValue = 0.0)
        assertEquals("Your collection is empty", title)
        assertTrue(text.contains("Add your first item"))
    }

    @Test
    fun summaryText_singularAndPlural() {
        assertEquals("1 item in your collection", SummaryNotification.summaryText(1, 10.0).first)
        assertEquals("5 items in your collection", SummaryNotification.summaryText(5, 100.0).first)
        assertTrue(SummaryNotification.summaryText(5, 100.0).second.contains("€"))
    }
}