package com.example.hamsterpos.domain

import java.util.Locale

object PromptPayQr {
    fun payload(promptPayId: String, amountSatang: Long): String {
        if (promptPayId.isBlank()) return ""
        fun f(id: String, value: String): String { return id + String.format(Locale.US, "%02d", value.length) + value }
        val target = promptPayId.filter { it.isDigit() }
        val targetType = when (target.length) {
            13 -> "02"
            10 -> "01"
            else -> "03"
        }
        val formattedTarget = if (targetType == "01") { ("0000000000000" + "66" + target.substring(1)).takeLast(13) } else { target }
        val data = mutableListOf<String>()
        data.add(f("00", "01"))
        data.add(f("01", "12"))
        data.add(f("29", f("00", "A000000677010111") + f(targetType, formattedTarget)))
        data.add(f("58", "TH"))
        data.add(f("53", "764"))
        data.add(f("54", Money.plain(amountSatang)))
        val dataToCrc = data.joinToString("") + "6304"
        val crc = crc16(dataToCrc)
        return dataToCrc + String.format(Locale.US, "%04X", crc).uppercase()
    }
}
