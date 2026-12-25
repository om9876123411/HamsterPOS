package com.example.hamsterpos.domain

object PromptPayId {
    fun normalize(input: String): String? {
        val cleaned = input.filterNot { it.isWhitespace() || it == '-' }
        if (!cleaned.all { it in '0'..'9' }) return null
        val isValidPhone = cleaned.length == 10 && cleaned.startsWith('0')
        val isValidNationalId = cleaned.length == 13
        return if (isValidPhone || isValidNationalId) cleaned else null
    }
}
