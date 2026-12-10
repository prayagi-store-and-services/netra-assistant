package com.prayagi.netraassistant.assistant

object PiiMasker {
    private val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
    private val aadhaarRegex = Regex("\\b\\d{4}\\s?\\d{4}\\s?\\d{4}\\b")
    private val panRegex = Regex("\\b[A-Z]{5}\\d{4}[A-Z]\\b")
    private val phoneRegex = Regex("\\b(?:\\+91)?[6-9]\\d{9}\\b")
    private val longDigitsRegex = Regex("\\b\\d{6,}\\b")

    fun mask(input: String): String {
        var result = input
        result = emailRegex.replace(result, "[EMAIL]")
        result = aadhaarRegex.replace(result, "[AADHAAR]")
        result = panRegex.replace(result, "[PAN]")
        result = phoneRegex.replace(result, "[PHONE]")
        result = longDigitsRegex.replace(result, "[DIGITS]")
        return result
    }
}
