package com.example.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.core.app.RemoteInput
import com.example.TOMessagesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as TOMessagesApp
        val repo = app.container.smsRepository
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_SMS_SENT -> {
                        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)
                        if (resultCode == Activity.RESULT_OK) {
                            repo.markMessageStatus(
                                messageId = messageId,
                                type = Telephony.Sms.MESSAGE_TYPE_SENT,
                                status = Telephony.Sms.STATUS_NONE,
                            )
                        } else {
                            val errExtra = intent.getIntExtra("errorCode", 0)
                            val encoded = ((errExtra and 0xFFFF) shl 8) or (resultCode and 0xFF)
                            android.util.Log.w(
                                "SmsActionReceiver",
                                "SMS failed id=$messageId resultCode=$resultCode errorCode=$errExtra"
                            )
                            repo.markMessageStatus(
                                messageId = messageId,
                                type = Telephony.Sms.MESSAGE_TYPE_FAILED,
                                status = encoded,
                            )
                        }
                    }

                    ACTION_SMS_DELIVERED -> {
                        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)
                        if (resultCode == Activity.RESULT_OK) {
                            repo.markMessageStatus(
                                messageId = messageId,
                                type = Telephony.Sms.MESSAGE_TYPE_SENT,
                                status = Telephony.Sms.STATUS_COMPLETE,
                            )
                        }
                    }

                    ACTION_MARK_READ -> {
                        val threadId = intent.getLongExtra(SmsNotificationHelper.EXTRA_THREAD_ID, -1L)
                        if (threadId >= 0L) {
                            repo.markThreadRead(threadId, true)
                            SmsNotificationHelper.cancelNotification(context, threadId)
                        }
                    }

                    ACTION_DIRECT_REPLY -> {
                        val threadId = intent.getLongExtra(SmsNotificationHelper.EXTRA_THREAD_ID, -1L)
                        val address = intent.getStringExtra(SmsNotificationHelper.EXTRA_ADDRESS).orEmpty()
                        val replyText = RemoteInput.getResultsFromIntent(intent)
                            ?.getCharSequence(SmsNotificationHelper.KEY_TEXT_REPLY)
                            ?.toString()
                            ?.trim()
                            .orEmpty()
                        if (address.isNotBlank() && replyText.isNotBlank()) {
                            repo.sendSms(address, replyText)
                            app.container.soundManager.playSendSound()
                        }
                        if (threadId >= 0L) {
                            repo.markThreadRead(threadId, true)
                            SmsNotificationHelper.cancelNotification(context, threadId)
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
        const val EXTRA_MESSAGE_ID = "extra_message_id"
    }
}
