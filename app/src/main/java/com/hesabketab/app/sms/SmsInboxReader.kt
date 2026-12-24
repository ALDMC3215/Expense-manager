package com.hesabketab.app.sms

import android.content.Context
import android.provider.Telephony
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SmsInboxReader {
    suspend fun readBankMessages(
        context: Context,
        limit: Int = 250
    ): List<ParsedBankSms> = withContext(Dispatchers.IO) {
        val results = mutableListOf<ParsedBankSms>()
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        val cursor = try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }

        cursor?.use { c ->
            val idIdx = c.getColumnIndex(Telephony.Sms._ID)
            val addrIdx = c.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIdx = c.getColumnIndex(Telephony.Sms.BODY)
            val dateIdx = c.getColumnIndex(Telephony.Sms.DATE)

            var scanned = 0
            while (c.moveToNext() && scanned < limit) {
                scanned++
                val id = if (idIdx >= 0) c.getString(idIdx) else ""
                val sender = if (addrIdx >= 0) (c.getString(addrIdx) ?: "") else ""
                val body = if (bodyIdx >= 0) (c.getString(bodyIdx) ?: "") else ""
                val date = if (dateIdx >= 0) c.getLong(dateIdx) else System.currentTimeMillis()

                val parsed = BankSmsParser.parse(
                    sender = sender,
                    body = body,
                    timestamp = date,
                    idHint = "sms_$id",
                    sourceChannel = "پیامک",
                    requireBalanceKeyword = true
                )
                if (parsed != null) {
                    results.add(parsed)
                }
            }
        }
        results
    }
}
