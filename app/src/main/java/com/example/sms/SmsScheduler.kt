package com.example.sms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.ScheduledMessageEntity

object SmsScheduler {
    fun schedule(context: Context, item: ScheduledMessageEntity) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_SEND_SCHEDULED
            putExtra(SmsActionReceiver.EXTRA_SCHEDULED_ID, item.id)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor(item.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = maxOf(item.scheduledAtMillis, System.currentTimeMillis() + 2_000L)
        try {
            // Inexact idle-safe alarm avoids requiring Play-restricted USE_EXACT_ALARM permission
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } catch (_: Exception) {
            try {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } catch (_: Exception) {
            }
        }
    }

    fun cancel(context: Context, scheduledId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_SEND_SCHEDULED
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor(scheduledId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun requestCodeFor(id: Long): Int = (700_000 + (id % 200_000)).toInt()
}
