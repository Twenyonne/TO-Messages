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
        val subId = extractIncomingSubId(intent, repo)

        val grouped = messages.groupBy { it.originatingAddress.orEmpty() }
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val prefs = app.container.preferencesManager.preferences.value
                val activeSims = repo.getActiveSims()
                val simPrefix = if (prefs.language == com.example.ui.theme.AppLanguage.PERSIAN) "سیم" else "SIM"
                val simLabel = if (activeSims.size >= 2 && subId >= 0) {
                    activeSims.firstOrNull { it.subscriptionId == subId }?.preferredDisplayLabel(simPrefix)
                } else null

                for ((address, parts) in grouped) {
                    val body = parts.joinToString(separator = "") { it.messageBody.orEmpty() }
                    val timestamp = parts.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
                    if (address.isBlank() || body.isBlank()) continue

                    val threadId = repo.insertIncomingSms(address, body, timestamp, subId)
                    if (subId >= 0) {
                        repo.setPreferredSim(threadId, address, subId)
                    }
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
                                subId = subId,
                                simLabel = simLabel,
                                prefs = prefs,
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun extractIncomingSubId(intent: Intent, repo: SmsRepository): Int {
        val candidates = listOf(
            android.telephony.SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX,
            "subscription",
            "sub_id",
        )
        for (key in candidates) {
            val value = intent.getIntExtra(key, -1)
            if (value >= 0) return value
        }
        val slotKeys = listOf("slot", "sim_id", "phone")
        for (key in slotKeys) {
            val slot = intent.getIntExtra(key, -1)
            if (slot >= 0) {
                repo.getActiveSims().firstOrNull { it.slotIndex == slot }?.let { return it.subscriptionId }
            }
        }
        return -1
    }
}
