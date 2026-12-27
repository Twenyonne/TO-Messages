package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.TOMessagesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val pendingResult = goAsync()
        val app = context.applicationContext as TOMessagesApp
        val repo = app.container.smsRepository
        val soundManager = app.container.soundManager
        val subId = intent.getIntExtra(
            android.telephony.SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX,
            intent.getIntExtra("subscription", -1),
        )

        val grouped = messages.groupBy { it.originatingAddress.orEmpty() }
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                for ((address, parts) in grouped) {
                    val body = parts.joinToString(separator = "") { it.messageBody.orEmpty() }
                    val timestamp = parts.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
                    if (address.isBlank() || body.isBlank()) continue

                    val threadId = repo.insertIncomingSms(address, body, timestamp, subId)
                    val isMuted = repo.isThreadMuted(threadId)
                    val contact = repo.resolveContact(address)
                    val displayName = contact?.name?.takeIf { it.isNotBlank() } ?: address

                    if (!isMuted) {
                        if (ActiveChatTracker.isViewingThread(threadId)) {
                            repo.markThreadRead(threadId, true)
                            soundManager.playReceivedInChatSound()
                        } else {
                            SmsNotificationHelper.showIncomingNotification(
                                context = context.applicationContext,
                                threadId = threadId,
                                address = address,
                                senderName = displayName,
                                body = body,
                                prefs = app.container.preferencesManager.preferences.value,
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
