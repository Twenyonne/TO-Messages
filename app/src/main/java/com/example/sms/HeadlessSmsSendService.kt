package com.example.sms

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.TelephonyManager
import com.example.TOMessagesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Required Service for Android Default SMS App quick-response from incoming call screen.
class HeadlessSmsSendService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == TelephonyManager.ACTION_RESPOND_VIA_MESSAGE) {
            val number = intent.data?.schemeSpecificPart?.substringBefore("?").orEmpty()
            val message = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            if (number.isNotBlank() && message.isNotBlank()) {
                val app = applicationContext as TOMessagesApp
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    app.container.smsRepository.sendSms(number, message)
                    stopSelf(startId)
                }
                return START_NOT_STICKY
            }
        }
        stopSelf(startId)
        return START_NOT_STICKY
    }
}
