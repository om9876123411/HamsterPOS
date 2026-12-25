package com.example.hamsterpos.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PromptPayIdTest {
    @Test fun normalizesValidPromptPayIds() {
        assertEquals("0812345678", PromptPayId.normalize("0812345678"))
        assertEquals("0812345678", PromptPayId.normalize("081-234-5678"))
        assertEquals("1234567890123", PromptPayId.normalize("1234567890123"))
    }

    @Test fun rejectsInvalidPromptPayIds() {
        listOf(
            "",
            "812345678",
            "1812345678",
            "08123456789",
            "08a2345678",
            "123456789012"
        ).forEach { assertNull(it, PromptPayId.normalize(it)) }
    }
}
