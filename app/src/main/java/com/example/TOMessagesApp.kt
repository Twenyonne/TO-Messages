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
    val appContext = app.applicationContext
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
        // Re-arm scheduled SMS alarms & warm notification channel asynchronously without slowing cold startup
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                SmsNotificationHelper.ensureChannel(this@TOMessagesApp, container.preferencesManager.preferences.value)
            } catch (_: Exception) {
            }
            try {
                container.database.messagesMetaDao().getAllScheduled().forEach { item ->
                    SmsScheduler.schedule(this@TOMessagesApp, item)
                }
            } catch (_: Exception) {
            }
        }
    }
}
