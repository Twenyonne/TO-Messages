package com.example

import android.app.Application
import com.example.audio.HapticManager
import com.example.audio.SoundManager
import com.example.data.PreferencesManager
import com.example.data.local.AppDatabase
import com.example.sms.SmsNotificationHelper
import com.example.sms.SmsRepository
import com.example.sms.SmsScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(app: Application) {
    val preferencesManager = PreferencesManager(app)
    val database = AppDatabase.getInstance(app)
    val smsRepository = SmsRepository(app, database.messagesMetaDao())
    val soundManager = SoundManager(app, preferencesManager)
    val hapticManager = HapticManager(app, preferencesManager)
}

class TOMessagesApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        SmsNotificationHelper.ensureChannel(this)
        // Re-arm any pending scheduled SMS alarms asynchronously without slowing cold startup
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                container.database.messagesMetaDao().getAllScheduled().forEach { item ->
                    SmsScheduler.schedule(this@TOMessagesApp, item)
                }
            } catch (_: Exception) {
            }
        }
    }
}
