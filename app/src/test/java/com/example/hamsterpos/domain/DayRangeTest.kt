package com.example.hamsterpos.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DayRangeTest {
    private val bangkok = TimeZone.getTimeZone("Asia/Bangkok")

    private fun timeInBangkok(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        millis: Int
    ): Long = Calendar.getInstance(bangkok).apply {
        set(year, month, day, hour, minute, second)
        set(Calendar.MILLISECOND, millis)
    }.timeInMillis

    @Test fun midnightBoundaryProducesDifferentRanges() {
        val beforeMidnight = timeInBangkok(2026, Calendar.JUNE, 15, 23, 59, 59, 999)
        val atMidnightNextDay = timeInBangkok(2026, Calendar.JUNE, 16, 0, 0, 0, 0)

        val day1 = dayRangeOf(beforeMidnight, bangkok)
        val day2 = dayRangeOf(atMidnightNextDay, bangkok)

        assertNotEquals(day1, day2)
        assertEquals(day1.end + 1L, day2.start)
    }

    @Test fun morningAndEveningOfSameDayProduceSameRange() {
        val morning = timeInBangkok(2026, Calendar.JUNE, 15, 8, 30, 0, 0)
        val evening = timeInBangkok(2026, Calendar.JUNE, 15, 21, 45, 12, 500)

        assertEquals(dayRangeOf(morning, bangkok), dayRangeOf(evening, bangkok))
    }

    @Test fun dayRangeSpansExactly24Hours() {
        val noon = timeInBangkok(2026, Calendar.JUNE, 15, 12, 0, 0, 0)
        val range = dayRangeOf(noon, bangkok)

        assertEquals(86_400_000L, range.end - range.start + 1L)
    }
}
