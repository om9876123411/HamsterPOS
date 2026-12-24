package com.example.hamsterpos.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun parsesBahtToSatang() {
        assertEquals(1000L, Money.parse("10"))
        assertEquals(10L, Money.parse("0.1"))
        assertEquals(123450L, Money.parse("1,234.50"))
    }

    @Test fun rejectsBadInput() {
        listOf("", "abc", "0", "-5", "1.005", "1e30").forEach { assertNull(it, Money.parse(it)) }
    }

    @Test fun plainKeepsTwoDecimals() {
        assertEquals("0.30", Money.plain(Money.parse("0.1")!! + Money.parse("0.2")!!))
    }
}
