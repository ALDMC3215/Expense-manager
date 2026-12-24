package com.hesabketab.app.sms

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.hesabketab.app.data.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BankNotificationListenerService : NotificationListenerService() {

    private val knownBankAppHints = listOf(
        "blubank", "blu", "wepod", "pasargad", "mellat", "melli", "bam",
        "saman", "saderat", "tejarat", "sepah", "keshavarzi", "shahr",
        "ayandeh", "parsian", "resalat", "mehr", "snapp", "asanpardakht", "ap", "digipay",
        "messaging", "mms", "sms"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val combined = listOf(title, bigText.ifBlank { text }).filter { it.isNotBlank() }.joinToString("\n")
        if (combined.isBlank()) return

        val pkgLower = sbn.packageName.lowercase()
        val isMessagingApp = pkgLower.contains("sms") || pkgLower.contains("mms") || pkgLower.contains("messaging")
        val isKnownFinanceApp = knownBankAppHints.any { pkgLower.contains(it) }

        // Messaging apps strictly require a balance keyword; dedicated bank app notifications also work with balance OR clear bank deposit/withdrawal text
        val requireBalance = isMessagingApp || !isKnownFinanceApp

        val parsed = BankSmsParser.parse(
            sender = title.ifBlank { sbn.packageName },
            body = combined,
            timestamp = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis(),
            idHint = "notif_${sbn.packageName}_${sbn.postTime / 1000L}",
            sourceChannel = "نوتیفیکیشن",
            requireBalanceKeyword = requireBalance
        ) ?: return

        val appContext = applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            AppDatabase.getInstance(appContext).bankEventDao().insertPending(parsed.toEntity())
            LiveSmsBus.emit(parsed)
        }
    }
}
