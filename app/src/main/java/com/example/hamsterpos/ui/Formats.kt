package com.example.hamsterpos.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formats {
    fun time(epochMillis: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))

    fun shortDateTime(epochMillis: Long): String =
        SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date(epochMillis))

    fun dateTime(epochMillis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(epochMillis))

    fun exportTimestamp(epochMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date(epochMillis))
}
