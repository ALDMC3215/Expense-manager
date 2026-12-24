package com.hesabketab.app.sms

import com.hesabketab.app.data.model.PendingBankEventEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.util.Formatters

data class ParsedBankSms(
    val sourceKey: String,
    val sender: String,
    val bankName: String,
    val rawBody: String,
    val timestamp: Long,
    val amountInToman: Long,
    val rawAmountInUnit: Long,
    val isRialSource: Boolean,
    val suggestedType: TransactionType,
    val suggestedTitle: String,
    val cardLast4: String?,
    val remainingBalanceToman: Long?,
    val sourceChannel: String = "پیامک"
) {
    fun toEntity(): PendingBankEventEntity = PendingBankEventEntity(
        sourceKey = sourceKey,
        sender = sender,
        bankName = bankName,
        rawBody = rawBody,
        timestamp = timestamp,
        amountInToman = amountInToman,
        rawAmountInUnit = rawAmountInUnit,
        isRialSource = isRialSource,
        suggestedType = suggestedType,
        suggestedTitle = suggestedTitle,
        cardLast4 = cardLast4,
        remainingBalanceToman = remainingBalanceToman,
        sourceChannel = sourceChannel
    )
}

fun PendingBankEventEntity.toParsedSms(): ParsedBankSms = ParsedBankSms(
    sourceKey = sourceKey,
    sender = sender,
    bankName = bankName,
    rawBody = rawBody,
    timestamp = timestamp,
    amountInToman = amountInToman,
    rawAmountInUnit = rawAmountInUnit,
    isRialSource = isRialSource,
    suggestedType = suggestedType,
    suggestedTitle = suggestedTitle,
    cardLast4 = cardLast4,
    remainingBalanceToman = remainingBalanceToman,
    sourceChannel = sourceChannel
)

object BankSmsParser {

    private val bankPatterns = listOf(
        "ملت" to listOf("ملت", "mellat", "behpardakht"),
        "ملی" to listOf("ملی", "melli", "bmi", "بام"),
        "بلوبانک" to listOf("بلو", "blu", "blubank"),
        "سامان" to listOf("سامان", "saman", "sb24"),
        "پاسارگاد" to listOf("پاسارگاد", "pasargad", "bpi", "ویپاد", "wepod"),
        "صادرات" to listOf("صادرات", "saderat", "سپهر", "sepehr"),
        "تجارت" to listOf("تجارت", "tejarat", "باجت"),
        "کشاورزی" to listOf("کشاورزی", "keshavarzi", "bki"),
        "سپه" to listOf("سپه", "sepah"),
        "شهر" to listOf("بانک شهر", "shahr"),
        "مسکن" to listOf("مسکن", "maskan"),
        "رفاه" to listOf("رفاه", "refah"),
        "آینده" to listOf("آینده", "ayandeh"),
        "پارسیان" to listOf("پارسیان", "parsian"),
        "اقتصاد نوین" to listOf("اقتصاد نوین", "enbank"),
        "رسالت" to listOf("رسالت", "resalat"),
        "مهر ایران" to listOf("مهر ایران", "mehriran", "qmb"),
        "دی" to listOf("بانک دی", "daybank"),
        "سینا" to listOf("بانک سینا", "sina"),
        "گردشگری" to listOf("گردشگری", "tourism"),
        "پست بانک" to listOf("پست بانک", "postbank")
    )

    private val otpKeywords = listOf(
        "رمز پویا", "رمز دوم", "رمز یکبار", "کد تایید", "کد تأیید", "کد ورود",
        "کد فعالسازی", "رمز اینترنتی", "cvv2", "otp", "verification code"
    )

    private val incomeKeywords = listOf(
        "واریز", "افزایش", "برگشت", "عودت", "بستانکار", "دریافت وجه", "سود", "حقوق", "به حساب", "شارژ حساب"
    )

    private val expenseKeywords = listOf(
        "برداشت", "خرید", "پرداخت", "کسر", "بدهکار", "قبض", "شارژ", "از حساب", "انتقال از", "انتقال وجه"
    )

    // Balance keywords at end/body of genuine bank SMS ("مانده", "مانده حساب", "باقی‌مانده", "موجودی")
    private val balanceKeywords = listOf(
        "مانده حساب", "مانده فعلی", "مانده", "باقی‌مانده", "باقی مانده", "باقیمانده", "موجودی", "balance"
    )

    private val labeledAmountRegex = Regex(
        """(?i)(مبلغ|برداشت|واریز|خرید|انتقال|پرداخت|کسر|افزایش|بدهکار|بستانکار)\s*[:：\-]?\s*([+\-]?[0-9۰-۹٠-٩,،.]+)\s*([+\-]?)\s*(ریال|تومان|rial|irr|toman)?"""
    )

    private val unitAmountRegex = Regex(
        """(?i)([+\-]?[0-9۰-۹٠-٩,،.]+)\s*([+\-]?)\s*(ریال|تومان|rial|irr|toman)"""
    )

    private val maskedCardTailRegex = Regex("""\*{2,}[^\d\r\n]{0,3}(\d{4})\b""")
    private val fallbackCardLast4Regex = Regex("""(?:کارت|حساب)\s*[:：\-]?\s*(?:\d{4,6}[*\-.\s]+)*(\d{4})\b""")

    fun parse(
        sender: String,
        body: String,
        timestamp: Long,
        idHint: String = "",
        sourceChannel: String = "پیامک",
        requireBalanceKeyword: Boolean = true
    ): ParsedBankSms? {
        val normalizedBody = Formatters.toEnglishDigits(body).trim()
        if (normalizedBody.isEmpty()) return null

        val lowerBody = normalizedBody.lowercase()
        val lowerSender = sender.lowercase()

        // Skip OTP / security code messages
        if (otpKeywords.any { lowerBody.contains(it) }) {
            return null
        }

        // Strict filter requested by user: only messages that include remaining account balance ("مانده", "باقی‌مانده", "موجودی")
        val hasBalanceIndicator = balanceKeywords.any { lowerBody.contains(it) }
        if (requireBalanceKeyword && !hasBalanceIndicator) {
            return null
        }

        val bankName = detectBank(lowerSender, lowerBody)

        val hasFinancialCue = bankName != null ||
            hasBalanceIndicator ||
            lowerBody.contains("ریال") ||
            lowerBody.contains("تومان") ||
            incomeKeywords.any { lowerBody.contains(it) } ||
            expenseKeywords.any { lowerBody.contains(it) }

        if (!hasFinancialCue) return null

        var rawAmount: Long? = null
        var unitToken: String? = null
        var signHint = 0
        var remainingBalanceToman: Long? = null

        val lines = normalizedBody.lines().map { it.trim() }.filter { it.isNotEmpty() }

        for (line in lines) {
            val lineLower = line.lowercase()
            val isBalanceLine = balanceKeywords.any { lineLower.contains(it) }

            if (isBalanceLine) {
                // Single-line bank SMS sometimes has both transaction & balance on the same line
                if (rawAmount == null) {
                    val labeled = labeledAmountRegex.find(line)
                    if (labeled != null) {
                        val parsed = cleanDigits(labeled.groupValues[2])
                        if (parsed != null && parsed > 0) {
                            rawAmount = parsed
                            unitToken = labeled.groupValues[4].lowercase().ifBlank { null }
                            val numStr = labeled.groupValues[2]
                            val trailingSign = labeled.groupValues[3]
                            if (numStr.startsWith("-") || trailingSign == "-") signHint = -1
                            else if (numStr.startsWith("+") || trailingSign == "+") signHint = 1
                        }
                    }
                }
                if (remainingBalanceToman == null) {
                    val afterBalance = line.substringAfter("مانده").let {
                        if (it == line) line.substringAfter("موجودی") else it
                    }.let {
                        if (it == line) line.substringAfter("باقی") else it
                    }
                    val m = unitAmountRegex.find(afterBalance) ?: Regex("""([0-9,،.]{3,})""").find(afterBalance)
                    if (m != null) {
                        val valLong = cleanDigits(m.groupValues[1])
                        if (valLong != null) {
                            val isToman = lineLower.contains("تومان") || lineLower.contains("toman")
                            remainingBalanceToman = if (isToman) valLong else valLong / 10L
                        }
                    }
                }
                continue
            }

            if (rawAmount == null) {
                val labeled = labeledAmountRegex.find(line)
                if (labeled != null) {
                    val numStr = labeled.groupValues[2]
                    val trailingSign = labeled.groupValues[3]
                    val parsed = cleanDigits(numStr)
                    if (parsed != null && parsed > 0) {
                        rawAmount = parsed
                        unitToken = labeled.groupValues[4].lowercase().ifBlank { null }
                        if (numStr.startsWith("-") || trailingSign == "-") signHint = -1
                        else if (numStr.startsWith("+") || trailingSign == "+") signHint = 1
                        continue
                    }
                }

                val withUnit = unitAmountRegex.find(line)
                if (withUnit != null) {
                    val numStr = withUnit.groupValues[1]
                    val trailingSign = withUnit.groupValues[2]
                    val parsed = cleanDigits(numStr)
                    if (parsed != null && parsed > 0) {
                        rawAmount = parsed
                        unitToken = withUnit.groupValues[3].lowercase()
                        if (numStr.startsWith("-") || trailingSign == "-") signHint = -1
                        else if (numStr.startsWith("+") || trailingSign == "+") signHint = 1
                    }
                }
            }
        }

        val finalRawAmount = rawAmount ?: return null
        if (finalRawAmount <= 0L) return null
        if (requireBalanceKeyword && remainingBalanceToman == null) {
            return null
        }

        val isTomanExplicit = unitToken == "تومان" || unitToken == "toman" ||
            (!lowerBody.contains("ریال") && !lowerBody.contains("rial") && !lowerBody.contains("irr") &&
                (lowerBody.contains("تومان") || lowerBody.contains("toman")))

        val isRialSource = !isTomanExplicit
        val amountInToman = if (isRialSource) {
            (finalRawAmount / 10L).coerceAtLeast(1L)
        } else {
            finalRawAmount
        }

        val suggestedType = when {
            signHint > 0 -> TransactionType.INCOME
            signHint < 0 -> TransactionType.EXPENSE
            incomeKeywords.any { lowerBody.contains(it) } &&
                !lowerBody.contains("برداشت") &&
                !lowerBody.contains("خرید") -> TransactionType.INCOME
            expenseKeywords.any { lowerBody.contains(it) } -> TransactionType.EXPENSE
            else -> TransactionType.EXPENSE
        }

        val resolvedBank = bankName ?: "بانک"
        val suggestedTitle = when {
            lowerBody.contains("خرید") -> "خرید کارتی ($resolvedBank)"
            lowerBody.contains("حقوق") -> "واریز حقوق ($resolvedBank)"
            lowerBody.contains("انتقال") && suggestedType == TransactionType.EXPENSE -> "کارت به کارت ($resolvedBank)"
            lowerBody.contains("قبض") -> "پرداخت قبض ($resolvedBank)"
            suggestedType == TransactionType.INCOME -> "واریزی $resolvedBank"
            else -> "برداشت $resolvedBank"
        }

        val cardLast4 = maskedCardTailRegex.find(normalizedBody)?.groupValues?.getOrNull(1)
            ?: fallbackCardLast4Regex.find(normalizedBody)?.groupValues?.getOrNull(1)
        val keyBase = if (idHint.isNotBlank()) idHint else "${sourceChannel}_${resolvedBank}_${timestamp / 60_000L}_${amountInToman}"

        return ParsedBankSms(
            sourceKey = keyBase,
            sender = sender,
            bankName = resolvedBank,
            rawBody = body.trim(),
            timestamp = timestamp,
            amountInToman = amountInToman,
            rawAmountInUnit = finalRawAmount,
            isRialSource = isRialSource,
            suggestedType = suggestedType,
            suggestedTitle = suggestedTitle,
            cardLast4 = cardLast4,
            remainingBalanceToman = remainingBalanceToman,
            sourceChannel = sourceChannel
        )
    }

    private fun detectBank(lowerSender: String, lowerBody: String): String? {
        for ((name, keywords) in bankPatterns) {
            if (keywords.any { lowerSender.contains(it) || lowerBody.contains(it) }) {
                return name
            }
        }
        return if (lowerBody.contains("بانک")) "بانک" else null
    }

    private fun cleanDigits(raw: String): Long? {
        val digits = raw.filter { it.isDigit() }
        return digits.toLongOrNull()
    }

    fun sampleMessages(): List<ParsedBankSms> {
        val now = System.currentTimeMillis()
        val samples = listOf(
            Triple(
                "MELLAT",
                "بانک ملت\nبرداشت مبلغ 2,850,000 ریال از حساب 1489\nخرید از کافه رادیو\nمانده: 42,150,000 ریال",
                now - 3_600_000L
            ),
            Triple(
                "BLUBANK",
                "بلو\nواریز +150,000,000 ریال به حساب شما\nحقوق ماهانه\nموجودی: 192,150,000 ریال",
                now - 86_400_000L
            ),
            Triple(
                "MELLI",
                "بانک ملی ایران\nانتقال وجه: 12,000,000 ریال-\nکارت: 6037****6219\nباقی‌مانده حساب: 30,150,000 ریال",
                now - 2 * 86_400_000L
            ),
            Triple(
                "SAMAN",
                "بانک سامان\nخرید 4,200,000 ریال\nداروخانه دکتر صادقی\nکارت ****0390\nمانده: 18,900,000 ریال",
                now - 3 * 86_400_000L
            )
        )
        return samples.mapIndexedNotNull { idx, (sender, body, ts) ->
            parse(sender = sender, body = body, timestamp = ts, idHint = "sample_$idx")
        }
    }
}
