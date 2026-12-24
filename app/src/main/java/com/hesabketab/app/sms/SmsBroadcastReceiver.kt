package com.hesabketab.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.hesabketab.app.data.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class SmsBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val grouped = messages.groupBy { it.originatingAddress ?: "" }
        val appContext = context.applicationContext
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(appContext).bankEventDao()
                for ((sender, parts) in grouped) {
                    val fullBody = parts.joinToString(separator = "") { it.messageBody ?: "" }
                    val ts = parts.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
                    val parsed = BankSmsParser.parse(
                        sender = sender,
                        body = fullBody,
                        timestamp = ts,
                        idHint = "live_sms_${sender}_${ts}",
                        sourceChannel = "پیامک",
                        requireBalanceKeyword = true
                    )
                    if (parsed != null) {
                        dao.insertPending(parsed.toEntity())
                        LiveSmsBus.emit(parsed)
                    }
                }
            } finally {
                pendingResult.finish()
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
