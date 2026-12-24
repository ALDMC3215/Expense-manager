package com.hesabketab.app.util

import com.hesabketab.app.data.model.CurrencyUnit
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Formatters {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun parseAmount(raw: String): Long? {
        val cleaned = toEnglishDigits(raw).filter { it.isDigit() }
        if (cleaned.isEmpty()) return null
        return cleaned.toLongOrNull()
    }

    fun formatNumber(value: Long, usePersianDigits: Boolean = true): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = if (usePersianDigits) '،' else ','
        }
        val df = DecimalFormat("#,###", symbols)
        val formatted = df.format(value)
        return if (usePersianDigits) toPersianDigits(formatted) else formatted
    }

    fun formatMoney(
        amountInToman: Long,
        unit: CurrencyUnit,
        usePersianDigits: Boolean = true,
        showSign: Boolean = false
    ): String {
        val scaled = amountInToman * unit.multiplier
        val absScaled = kotlin.math.abs(scaled)
        val num = formatNumber(absScaled, usePersianDigits)
        val prefix = when {
            scaled < 0 -> "−"
            showSign && scaled > 0 -> "+"
            else -> ""
        }
        return "$prefix$num ${unit.labelFa}"
    }

    fun formatCompactMoney(
        amountInToman: Long,
        unit: CurrencyUnit,
        usePersianDigits: Boolean = true
    ): String {
        val scaled = kotlin.math.abs(amountInToman * unit.multiplier)
        val raw = when {
            scaled >= 1_000_000L -> {
                val m = scaled / 1_000_000.0
                val str = if (m % 1.0 == 0.0) "${m.toLong()} م" else String.format(Locale.US, "%.1f م", m)
                str
            }
            scaled >= 1_000L -> {
                val k = scaled / 1_000L
                "$k هـ"
            }
            else -> scaled.toString()
        }
        return if (usePersianDigits) toPersianDigits(raw) else raw
    }
}
