package com.example.hamsterpos.domain

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// เงินทั้งแอปเก็บเป็นสตางค์ (Long)
object Money {
    // รับเฉพาะค่ามากกว่า 0 และทศนิยมไม่เกิน 2 ตำแหน่ง
    fun parse(text: String): Long? {
        val value = text.trim().replace(",", "").toBigDecimalOrNull() ?: return null
        if (value.signum() <= 0) return null
        return runCatching { value.movePointRight(2).longValueExact() }.getOrNull()
    }

    // สำหรับช่องกรอก, QR และ CSV เช่น 1234.50
    fun plain(satang: Long): String = BigDecimal.valueOf(satang, 2).toPlainString()

    fun number(satang: Long): String =
        NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(BigDecimal.valueOf(satang, 2))

    fun baht(satang: Long): String =
        NumberFormat.getCurrencyInstance(Locale("th", "TH")).format(BigDecimal.valueOf(satang, 2))
}
