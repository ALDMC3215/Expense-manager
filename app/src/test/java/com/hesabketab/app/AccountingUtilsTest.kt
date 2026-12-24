package com.hesabketab.app

import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.sms.BankSmsParser
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountingUtilsTest {
    @Test
    fun gregorianToJalaliAndBack_isConsistent() {
        val (jy, jm, jd) = JalaliDate.gregorianToJalali(2026, 3, 21)
        assertEquals(1405, jy)
        assertEquals(1, jm)
        assertEquals(1, jd)

        val (gy, gm, gd) = JalaliDate.jalaliToGregorian(1405, 1, 1)
        assertEquals(2026, gy)
        assertEquals(3, gm)
        assertEquals(21, gd)
    }

    @Test
    fun jalaliLeapYear_worksCorrectly() {
        assertTrue(JalaliDate.isLeapYear(1403))
        assertEquals(30, JalaliDate.daysInMonth(1403, 12))
        assertEquals(29, JalaliDate.daysInMonth(1404, 12))
    }

    @Test
    fun formatters_convertDigitsAndMoney() {
        assertEquals("۱۲۳،۴۵۶ تومان", Formatters.formatMoney(123456L, CurrencyUnit.TOMAN, usePersianDigits = true))
        assertEquals("1,234,560 ریال", Formatters.formatMoney(123456L, CurrencyUnit.RIAL, usePersianDigits = false))
        assertEquals(50000L, Formatters.parseAmount("۵۰،۰۰۰"))
    }

    @Test
    fun bankSmsParser_extractsMellatWithdrawalAndIgnoresBalance() {
        val sms = BankSmsParser.parse(
            sender = "MELLAT",
            body = "بانک ملت\nبرداشت مبلغ 2,850,000 ریال از حساب 1489\nمانده: 42,150,000 ریال",
            timestamp = 1700000000000L
        )
        assertNotNull(sms)
        assertEquals("ملت", sms!!.bankName)
        assertEquals(TransactionType.EXPENSE, sms.suggestedType)
        assertEquals(285_000L, sms.amountInToman)
        assertEquals(4_215_000L, sms.remainingBalanceToman)
    }

    @Test
    fun bankSmsParser_extractsBluBankDepositAndCardLast4() {
        val sms = BankSmsParser.parse(
            sender = "BLUBANK",
            body = "بلو\nواریز +150,000,000 ریال\nکارت 6219****0390\nباقی‌مانده حساب: 192,150,000 ریال",
            timestamp = 1700000000000L
        )
        assertNotNull(sms)
        assertEquals("بلوبانک", sms!!.bankName)
        assertEquals(TransactionType.INCOME, sms.suggestedType)
        assertEquals(15_000_000L, sms.amountInToman)
        assertEquals("0390", sms.cardLast4)
    }

    @Test
    fun bankSmsParser_ignoresOtpMessages() {
        val otp = BankSmsParser.parse(
            sender = "SAMAN",
            body = "رمز پویا: 482910\nمبلغ: 5,000,000 ریال\nمانده: 10,000,000 ریال",
            timestamp = 1700000000000L
        )
        assertNull(otp)
    }

    @Test
    fun bankSmsParser_ignoresMessagesWithoutBalanceLine() {
        val promo = BankSmsParser.parse(
            sender = "SHOP",
            body = "جشنواره خرید ۵۰۰,۰۰۰ ریال هدیه تخفیف بانک ملت فقط امروز",
            timestamp = 1700000000000L,
            requireBalanceKeyword = true
        )
        assertNull(promo)
    }

    @Test
    fun formatters_compactMoneyWorks() {
        assertEquals("۶۴۰ هـ", Formatters.formatCompactMoney(640_000L, CurrencyUnit.TOMAN, usePersianDigits = true))
        assertEquals("2.5 م", Formatters.formatCompactMoney(2_500_000L, CurrencyUnit.TOMAN, usePersianDigits = false))
    }
}
