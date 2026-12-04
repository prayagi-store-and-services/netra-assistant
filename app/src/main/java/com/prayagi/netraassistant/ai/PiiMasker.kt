package com.prayagi.netraassistant.ai

/**
 * Masks personal identifiers before any text leaves the phone (scope addendum rule:
 * no Aadhaar, bank or phone numbers are sent to the AI provider).
 */
object PiiMasker {
    private val aadhaar = Regex("(?<!\\d)\\d{4}[ -]?\\d{4}[ -]?\\d{4}(?!\\d)")
    private val pan = Regex("(?i)\\b[A-Z]{5}\\d{4}[A-Z]\\b")
    private val phone = Regex("(?<!\\d)(?:\\+?91[ -]?)?[6-9]\\d{4}[ -]?\\d{5}(?!\\d)")
    private val longDigits = Regex("(?<!\\d)\\d{9,18}(?!\\d)")
    private val email = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

    fun mask(text: String): String {
        var t = text
        t = email.replace(t, "[EMAIL]")
        t = pan.replace(t, "[PAN]")
        t = aadhaar.replace(t, "[AADHAAR]")
        t = phone.replace(t, "[PHONE]")
        t = longDigits.replace(t, "[NUMBER]")
        return t
    }
}
