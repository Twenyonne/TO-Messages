package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Required BroadcastReceiver component for Android Default SMS App eligibility.
class MmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Incoming WAP push / MMS delivery hook required for ROLE_SMS.
    }
}
