package com.example

import android.app.Application
import com.example.audio.HapticManager
import com.example.audio.SoundManager
import com.example.data.PreferencesManager
import com.example.data.local.AppDatabase
import com.example.sms.SmsNotificationHelper
import com.example.sms.SmsRepository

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
    }
}
