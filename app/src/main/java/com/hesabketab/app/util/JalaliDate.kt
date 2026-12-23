package com.hesabketab.app.util

import java.util.Calendar
import java.util.TimeZone

data class JalaliDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) {
    fun monthName(): String = MONTH_NAMES.getOrElse(month - 1) { "" }

    fun formatFull(persianDigits: Boolean = true): String {
        val text = "$day ${monthName()} $year"
        return if (persianDigits) Formatters.toPersianDigits(text) else text
    }

    fun formatNumeric(persianDigits: Boolean = true): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        val text = "$year/$m/$d"
        return if (persianDigits) Formatters.toPersianDigits(text) else text
    }

    fun formatMonthYear(persianDigits: Boolean = true): String {
        val text = "${monthName()} $year"
        return if (persianDigits) Formatters.toPersianDigits(text) else text
    }

    fun previousMonth(): JalaliDate {
        return if (month == 1) JalaliDate(year - 1, 12, 1) else JalaliDate(year, month - 1, 1)
    }

    fun nextMonth(): JalaliDate {
        return if (month == 12) JalaliDate(year + 1, 1, 1) else JalaliDate(year, month + 1, 1)
    }

    fun toEpochMillis(hour: Int = 12, minute: Int = 0): Long {
        val (gy, gm, gd) = jalaliToGregorian(year, month, day)
        val cal = Calendar.getInstance()
        cal.set(gy, gm - 1, gd, hour, minute, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    companion object {
        val MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        fun today(): JalaliDate = fromEpochMillis(System.currentTimeMillis())

        fun fromEpochMillis(millis: Long): JalaliDate {
            val cal = Calendar.getInstance(TimeZone.getDefault())
            cal.timeInMillis = millis
            val gy = cal.get(Calendar.YEAR)
            val gm = cal.get(Calendar.MONTH) + 1
            val gd = cal.get(Calendar.DAY_OF_MONTH)
            val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
            return JalaliDate(jy, jm, jd)
        }

        fun isLeapYear(jy: Int): Boolean {
            val breaks = intArrayOf(
                -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
                1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
            )
            var jp = breaks[0]
            var jump = 0
            for (i in 1 until breaks.size) {
                val jm = breaks[i]
                jump = jm - jp
                if (jy < jm) break
                jp = jm
            }
            var n = jy - jp
            if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
            var leap = (((n + 1) % 33) - 1) % 4
            if (leap == -1) leap = 4
            return leap == 0
        }

        fun daysInMonth(jy: Int, jm: Int): Int = when {
            jm <= 6 -> 31
            jm <= 11 -> 30
            else -> if (isLeapYear(jy)) 30 else 29
        }

        fun monthBoundsMillis(jy: Int, jm: Int): Pair<Long, Long> {
            val (gy1, gm1, gd1) = jalaliToGregorian(jy, jm, 1)
            val startCal = Calendar.getInstance().apply {
                set(gy1, gm1 - 1, gd1, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val lastDay = daysInMonth(jy, jm)
            val (gy2, gm2, gd2) = jalaliToGregorian(jy, jm, lastDay)
            val endCal = Calendar.getInstance().apply {
                set(gy2, gm2 - 1, gd2, 23, 59, 59)
                set(Calendar.MILLISECOND, 999)
            }
            return startCal.timeInMillis to endCal.timeInMillis
        }

        fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
            val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
                ((gy2 + 399) / 400) + gd + gdm[gm - 1]
            var jy = -1595 + (33 * (days / 12053))
            days %= 12053
            jy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                jy += (days - 1) / 365
                days = (days - 1) % 365
            }
            val jm = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
            val jd = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)
            return Triple(jy, jm, jd)
        }

        fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
            val jy1 = jy + 1595
            var days = -355668 + (365 * jy1) + ((jy1 / 33) * 8) + (((jy1 % 33) + 3) / 4) + jd +
                if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
            var gy = 400 * (days / 146097)
            days %= 146097
            if (days > 36524) {
                gy += 100 * (--days / 36524)
                days %= 36524
                if (days >= 365) days++
            }
            gy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                gy += (days - 1) / 365
                days = (days - 1) % 365
            }
            var gd = days + 1
            val salA = intArrayOf(
                0, 31, if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
                31, 30, 31, 30, 31, 31, 30, 31, 30, 31
            )
            var gm = 0
            while (gm < 13 && gd > salA[gm]) {
                gd -= salA[gm]
                gm++
            }
            return Triple(gy, gm, gd)
        }
    }
}
