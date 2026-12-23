package com.hesabketab.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class SmsBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val grouped = messages.groupBy { it.originatingAddress ?: "" }
        for ((sender, parts) in grouped) {
            val fullBody = parts.joinToString(separator = "") { it.messageBody ?: "" }
            val ts = parts.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
            val parsed = BankSmsParser.parse(
                sender = sender,
                body = fullBody,
                timestamp = ts,
                idHint = "live_${sender}_${ts}"
            )
            if (parsed != null) {
                LiveSmsBus.emit(parsed)
            }
        }
    }
}

object LiveSmsBus {
    private val _incoming = MutableSharedFlow<ParsedBankSms>(extraBufferCapacity = 16)
    val incoming: SharedFlow<ParsedBankSms> = _incoming.asSharedFlow()

    fun emit(sms: ParsedBankSms) {
        _incoming.tryEmit(sms)
    }
}
