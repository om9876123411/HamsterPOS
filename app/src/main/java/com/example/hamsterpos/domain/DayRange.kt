package com.example.hamsterpos.domain

import java.util.Calendar
import java.util.TimeZone

data class DayRange(val start: Long, val end: Long)

fun dayRangeOf(now: Long, zone: TimeZone): DayRange {
    val calendar = Calendar.getInstance(zone)
    calendar.timeInMillis = now
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val start = calendar.timeInMillis

    calendar.add(Calendar.DAY_OF_MONTH, 1)
    val end = calendar.timeInMillis - 1L
    return DayRange(start = start, end = end)
}
