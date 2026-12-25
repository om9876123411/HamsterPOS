package com.example.hamsterpos.domain

import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SalesCsv {
    private const val BOM = "\uFEFF"
    private const val HEADER = "ID,วันที่,เวลา,สินค้า,จำนวน,ราคาต่อหน่วย,รวมรายการ,ช่องทางชำระเงิน"

    fun build(
        transactions: List<Transaction>,
        items: List<TransactionItem>,
        zone: TimeZone = TimeZone.getDefault()
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zone }
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US).apply { timeZone = zone }
        val itemsByTransaction = items.groupBy { it.transactionId }

        return buildString {
            append(BOM)
            append(HEADER).append('\n')
            transactions.forEach { transaction ->
                val date = Date(transaction.createdAt)
                val dateText = dateFormat.format(date)
                val timeText = timeFormat.format(date)
                val paymentText = escape(transaction.paymentMethod.label)
                val txItems = itemsByTransaction[transaction.id.toLong()].orEmpty()

                if (txItems.isEmpty()) {
                    append(transaction.id).append(',')
                    append(dateText).append(',')
                    append(timeText).append(',')
                    append("").append(',')
                    append("").append(',')
                    append("").append(',')
                    append(Money.plain(transaction.totalSatang)).append(',')
                    append(paymentText).append('\n')
                } else {
                    txItems.forEach { item ->
                        val safeName = escape(guardFormula(item.productName))
                        val lineTotalSatang = item.unitPriceSatang * item.quantity
                        append(transaction.id).append(',')
                        append(dateText).append(',')
                        append(timeText).append(',')
                        append(safeName).append(',')
                        append(item.quantity).append(',')
                        append(Money.plain(item.unitPriceSatang)).append(',')
                        append(Money.plain(lineTotalSatang)).append(',')
                        append(paymentText).append('\n')
                    }
                }
            }
        }
    }

    private fun guardFormula(value: String): String =
        if (value.isNotEmpty() && value[0] in charArrayOf('=', '+', '-', '@')) "'$value" else value

    private fun escape(value: String): String {
        val needsQuote = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuote) "\"${value.replace("\"", "\"\"")}\"" else value
    }
}
