package com.example.hamsterpos.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PromptPayQrTest {
    @Test fun generatesMobilePayload() {
        assertEquals(
            "00020101021229370016A000000677010111011300668123456785802TH5303764540537.50630447D9",
            PromptPayQr.payload("0812345678", 3750L)
        )
    }

    @Test fun generatesNationalIdPayload() {
        assertEquals(
            "00020101021229370016A000000677010111021312345678901235802TH53037645406100.006304BB6C",
            PromptPayQr.payload("1234567890123", 10000L)
        )
    }

    @Test fun returnsEmptyForBlankPromptPayId() {
        assertEquals("", PromptPayQr.payload("", 3750L))
    }
}
