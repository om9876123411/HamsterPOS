package com.example.hamsterpos.domain

import com.example.hamsterpos.data.model.PaymentMethod
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SalesCsvTest {
    private val bangkok = TimeZone.getTimeZone("Asia/Bangkok")

    private fun fixedTime(): Long = Calendar.getInstance(bangkok).apply {
        set(2026, Calendar.JUNE, 15, 9, 5, 3)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test fun includesBomAndHeader() {
        val csv = SalesCsv.build(emptyList(), emptyList(), bangkok)

        assertTrue(csv.startsWith("\uFEFF"))
        assertEquals(
            "\uFEFFID,วันที่,เวลา,สินค้า,จำนวน,ราคาต่อหน่วย,รวมรายการ,ช่องทางชำระเงิน\n",
            csv
        )
    }

    @Test fun escapesCommaAndQuotesAndGuardsFormulaPrefix() {
        val tx = Transaction(id = 1, totalSatang = 2500L, paymentMethod = PaymentMethod.CASH, createdAt = fixedTime())
        val items = listOf(
            TransactionItem(id = 1, transactionId = 1L, productName = "กาแฟ, \"เย็น\"", unitPriceSatang = 1500L, quantity = 1),
            TransactionItem(id = 2, transactionId = 1L, productName = "=SUM(A1:A2)", unitPriceSatang = 1000L, quantity = 1)
        )

        val lines = SalesCsv.build(listOf(tx), items, bangkok).trimEnd('\n').lines()

        assertEquals(3, lines.size)
        assertEquals("1,2026-06-15,09:05:03,\"กาแฟ, \"\"เย็น\"\"\",1,15.00,15.00,เงินสด", lines[1])
        assertEquals("1,2026-06-15,09:05:03,'=SUM(A1:A2),1,10.00,10.00,เงินสด", lines[2])
    }

    @Test fun outputsOneRowPerItemAndFormatsLineTotal() {
        val tx = Transaction(id = 7, totalSatang = 5750L, paymentMethod = PaymentMethod.QR, createdAt = fixedTime())
        val items = listOf(
            TransactionItem(id = 1, transactionId = 7L, productName = "น้ำดื่ม", unitPriceSatang = 1250L, quantity = 3),
            TransactionItem(id = 2, transactionId = 7L, productName = "ขนมปัง", unitPriceSatang = 2000L, quantity = 1)
        )

        val lines = SalesCsv.build(listOf(tx), items, bangkok).trimEnd('\n').lines()

        assertEquals(3, lines.size)
        assertEquals("7,2026-06-15,09:05:03,น้ำดื่ม,3,12.50,37.50,สแกน QR", lines[1])
        assertEquals("7,2026-06-15,09:05:03,ขนมปัง,1,20.00,20.00,สแกน QR", lines[2])
    }
}
