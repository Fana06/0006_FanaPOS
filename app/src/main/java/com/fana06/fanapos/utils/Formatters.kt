package com.fana06.fanapos.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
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

    fun formatDateTime(isoString: String): String {
        if (isoString.isBlank()) return "-"
        val clean = isoString.replace("Z", "")
        val inputPatterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd"
        )
        for (pattern in inputPatterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).parse(clean)
            }.getOrNull()
            if (parsed != null) {
                val outPattern = if (pattern == "yyyy-MM-dd") "dd MMM yyyy" else "dd MMM yyyy, HH:mm"
                return SimpleDateFormat(outPattern, indonesiaLocale).format(parsed)
            }
        }
        return isoString
    }

    fun todayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    }
}
