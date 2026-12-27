package com.example.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import androidx.core.app.RemoteInput
import com.example.TOMessagesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // CRITICAL: Capture resultCode synchronously on onReceive thread BEFORE goAsync()/coroutine!
        // Reading resultCode inside Dispatchers.IO can return 0 (RESULT_CANCELED), falsely marking
        // successfully delivered SMS messages as "Not Delivered".
        val action = intent.action
        val capturedResultCode = resultCode
        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)
        val subId = intent.getIntExtra(EXTRA_SUB_ID, -1)
        val errExtra = intent.getIntExtra("errorCode", 0)
        val threadId = intent.getLongExtra(SmsNotificationHelper.EXTRA_THREAD_ID, -1L)
        val address = intent.getStringExtra(SmsNotificationHelper.EXTRA_ADDRESS).orEmpty()
        val extraSenderName = intent.getStringExtra(SmsNotificationHelper.EXTRA_SENDER_NAME).orEmpty()
        val extraSimLabel = intent.getStringExtra(SmsNotificationHelper.EXTRA_SIM_LABEL)
        val scheduledId = intent.getLongExtra(EXTRA_SCHEDULED_ID, -1L)
        val replyText = if (action == ACTION_DIRECT_REPLY) {
            RemoteInput.getResultsFromIntent(intent)
                ?.getCharSequence(SmsNotificationHelper.KEY_TEXT_REPLY)
                ?.toString()
                ?.trim()
                .orEmpty()
        } else ""

        val app = context.applicationContext as TOMessagesApp
        val repo = app.container.smsRepository
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_SMS_SENT -> {
                        if (capturedResultCode == Activity.RESULT_OK) {
                            repo.markMessageStatus(
                                messageId = messageId,
                                type = Telephony.Sms.MESSAGE_TYPE_SENT,
                                status = Telephony.Sms.STATUS_NONE,
                                preserveDelivered = true,
                            )
                        } else {
                            val encoded = ((errExtra and 0xFFFF) shl 8) or (capturedResultCode and 0xFF)
                            Log.w(
                                "SmsActionReceiver",
                                "SMS failed id=$messageId subId=$subId resultCode=$capturedResultCode errorCode=$errExtra"
                            )
                            repo.markMessageStatus(
                                messageId = messageId,
                                type = Telephony.Sms.MESSAGE_TYPE_FAILED,
                                status = encoded,
                                preserveDelivered = true,
                            )
                        }
                    }

                    ACTION_SMS_DELIVERED -> {
                        if (capturedResultCode == Activity.RESULT_OK) {
                            repo.markMessageStatus(
                                messageId = messageId,
                                type = Telephony.Sms.MESSAGE_TYPE_SENT,
                                status = Telephony.Sms.STATUS_COMPLETE,
                            )
                        }
                    }

                    ACTION_MARK_READ -> {
                        if (threadId >= 0L) {
                            repo.markThreadRead(threadId, true)
                            SmsNotificationHelper.cancelNotification(context, threadId)
                        }
                    }

                    ACTION_DIRECT_REPLY -> {
                        val prefs = app.container.preferencesManager.preferences.value
                        if (address.isNotBlank() && replyText.isNotBlank()) {
                            repo.sendSms(
                                address = address,
                                body = replyText,
                                subId = subId,
                                requestDeliveryReport = prefs.deliveryReportsEnabled,
                            )
                            app.container.soundManager.playSendSound()
                        }
                        if (threadId >= 0L) {
                            repo.markThreadRead(threadId, true)
                            if (replyText.isNotBlank()) {
                                val resolvedName = extraSenderName.ifBlank {
                                    repo.resolveContact(address)?.name?.takeIf { it.isNotBlank() } ?: address
                                }
                                SmsNotificationHelper.appendDirectReplyToNotification(
                                    context = context.applicationContext,
                                    threadId = threadId,
                                    address = address,
                                    senderName = resolvedName,
                                    replyText = replyText,
                                    subId = subId,
                                    simLabel = extraSimLabel,
                                    prefs = prefs,
                                )
                            } else {
                                SmsNotificationHelper.cancelNotification(context, threadId)
                            }
                        }
                    }

                    ACTION_SEND_SCHEDULED -> {
                        if (scheduledId > 0L) {
                            val dao = app.container.database.messagesMetaDao()
                            val scheduled = dao.getScheduledById(scheduledId)
                            if (scheduled != null) {
                                dao.deleteScheduled(scheduledId)
                                repo.sendSms(
                                    address = scheduled.address,
                                    body = scheduled.body,
                                    subId = scheduled.subId,
                                    requestDeliveryReport = app.container.preferencesManager.preferences.value.deliveryReportsEnabled,
                                )
                                app.container.soundManager.playSendSound()
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_SMS_SENT = "com.example.action.SMS_SENT"
        const val ACTION_SMS_DELIVERED = "com.example.action.SMS_DELIVERED"
        const val ACTION_MARK_READ = "com.example.action.MARK_READ"
        const val ACTION_DIRECT_REPLY = "com.example.action.DIRECT_REPLY"
        const val ACTION_SEND_SCHEDULED = "com.example.action.SEND_SCHEDULED"
        const val EXTRA_MESSAGE_ID = "extra_message_id"
        const val EXTRA_SUB_ID = "extra_sub_id"
        const val EXTRA_SCHEDULED_ID = "extra_scheduled_id"
    }
}
