package com.fana06.fanapos.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val indonesiaLocale: Locale = Locale.forLanguageTag("id-ID")
    private val currencyFormat = NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: Double): String {
        val formatted = currencyFormat.format(amount)
        return formatted.replace("Rp", "Rp ").replace("  ", " ").trim()
    }

    private fun parseIsoDate(isoString: String): Pair<Date, Boolean>? {
        if (isoString.isBlank()) return null
        val clean = isoString.replace("Z", "")
        val inputPatterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS" to true,
            "yyyy-MM-dd'T'HH:mm:ss" to true,
            "yyyy-MM-dd HH:mm:ss" to true,
            "yyyy-MM-dd" to false
        )
        for ((pattern, hasTime) in inputPatterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).parse(clean)
            }.getOrNull()
            if (parsed != null) return parsed to hasTime
        }
        return null
    }

    fun formatDateTime(isoString: String): String {
        if (isoString.isBlank()) return "-"
        val (parsed, hasTime) = parseIsoDate(isoString) ?: return isoString
        val outPattern = if (hasTime) "dd MMM yyyy, HH:mm" else "dd MMM yyyy"
        return SimpleDateFormat(outPattern, indonesiaLocale).format(parsed)
    }

    fun formatTimeOnly(isoString: String): String {
        val (parsed, hasTime) = parseIsoDate(isoString) ?: return "-"
        if (!hasTime) return "-"
        return SimpleDateFormat("HH:mm", indonesiaLocale).format(parsed)
    }

    fun formatDateOnly(isoString: String): String {
        if (isoString.isBlank()) return "-"
        val (parsed, _) = parseIsoDate(isoString) ?: return isoString
        return SimpleDateFormat("dd MMM yyyy", indonesiaLocale).format(parsed)
    }

    fun todayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
