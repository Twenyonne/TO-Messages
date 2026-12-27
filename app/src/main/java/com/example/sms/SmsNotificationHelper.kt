package com.example.sms

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.MainActivity
import com.example.data.AppPreferences
import com.example.data.PreferencesManager
import com.example.data.ReceiveChime
import java.io.File

object SmsNotificationHelper {
    private const val LEGACY_CHANNEL_ID_SMS = "to_messages_incoming_sms"
    private const val CHANNEL_SILENT = "to_messages_sms_silent_v2"
    private const val CHANNEL_TRITONE = "to_messages_sms_tritone_v2"
    private const val CHANNEL_NOTE = "to_messages_sms_note_v2"
    private const val CHANNEL_AURORA = "to_messages_sms_aurora_v2"
    private const val CHANNEL_CUSTOM_PREFIX = "to_messages_sms_custom_"
    private const val CHIME_CACHE_DIR = "notification_chimes"

    const val EXTRA_THREAD_ID = "extra_thread_id"
    const val EXTRA_ADDRESS = "extra_address"
    const val KEY_TEXT_REPLY = "key_text_reply"

    private val notificationAudioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

    fun ensureChannel(
        context: Context,
        prefs: AppPreferences = PreferencesManager(context).preferences.value,
    ): Pair<String, Uri?> {
        val (channelId, soundUri) = resolveChannelAndSound(context.applicationContext, prefs)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
                ?: return channelId to soundUri

            // Remove old silent-only channel ID from earlier releases so system notifications use sound channels cleanly
            try {
                if (manager.getNotificationChannel(LEGACY_CHANNEL_ID_SMS) != null) {
                    manager.deleteNotificationChannel(LEGACY_CHANNEL_ID_SMS)
                }
                if (channelId.startsWith(CHANNEL_CUSTOM_PREFIX)) {
                    manager.notificationChannels.orEmpty()
                        .filter { it.id.startsWith(CHANNEL_CUSTOM_PREFIX) && it.id != channelId }
                        .forEach { stale -> manager.deleteNotificationChannel(stale.id) }
                }
            } catch (_: Exception) {
            }

            if (manager.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(
                    channelId,
                    context.getString(R.string.notification_channel_sms_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_sms_desc)
                    if (soundUri != null) {
                        setSound(soundUri, notificationAudioAttributes)
                    } else {
                        setSound(null, null)
                    }
                    enableVibration(true)
                    enableLights(true)
                    lightColor = 0xFF14A892.toInt()
                    lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                    setShowBadge(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
        return channelId to soundUri
    }

    private fun resolveChannelAndSound(
        appContext: Context,
        prefs: AppPreferences,
    ): Pair<String, Uri?> {
        if (!prefs.soundsEnabled) {
            return CHANNEL_SILENT to null
        }
        val customUriString = prefs.customReceiveSoundUri
        if (!customUriString.isNullOrBlank()) {
            resolveCustomSoundFileUri(appContext, customUriString)?.let { cachedPair ->
                return cachedPair
            }
        }
        return builtInChannelAndUri(appContext, prefs.receiveChime)
    }

    private fun builtInChannelAndUri(appContext: Context, chime: ReceiveChime): Pair<String, Uri> {
        val (channelId, rawRes) = when (chime) {
            ReceiveChime.TRI_TONE -> CHANNEL_TRITONE to R.raw.snd_receive_chime
            ReceiveChime.CRYSTAL_NOTE -> CHANNEL_NOTE to R.raw.snd_note_ding
            ReceiveChime.AURORA -> CHANNEL_AURORA to R.raw.snd_aurora_chime
        }
        val uri = Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${appContext.packageName}/$rawRes")
        return channelId to uri
    }

    private fun resolveCustomSoundFileUri(
        appContext: Context,
        uriString: String,
    ): Pair<String, Uri>? {
        return try {
            val sourceUri = Uri.parse(uriString)
            val hash = (uriString.hashCode() and 0x7FFFFFFF).toString(16)
            val cacheDir = File(appContext.filesDir, CHIME_CACHE_DIR).apply { mkdirs() }
            val mime = appContext.contentResolver.getType(sourceUri)
            val ext = MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mime)
                ?.takeIf { it.isNotBlank() && it.length <= 5 }
                ?: "mp3"
            val targetFile = File(cacheDir, "custom_receive_$hash.$ext")

            if (!targetFile.exists() || targetFile.length() == 0L) {
                cacheDir.listFiles()
                    ?.filter { it.name.startsWith("custom_receive_") && it.name != targetFile.name }
                    ?.forEach { it.delete() }
                appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return null
            }

            if (!targetFile.exists() || targetFile.length() == 0L) return null

            val sharedUri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                targetFile,
            )
            // Grant SystemUI and system_server permission to read the cached custom chime directly
            for (pkg in listOf("android", "com.android.systemui")) {
                try {
                    appContext.grantUriPermission(pkg, sharedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
            }
            "${CHANNEL_CUSTOM_PREFIX}$hash" to sharedUri
        } catch (e: Exception) {
            Log.w("SmsNotificationHelper", "Failed caching custom chime URI, using built-in", e)
            null
        }
    }

    fun showIncomingNotification(
        context: Context,
        threadId: Long,
        address: String,
        senderName: String,
        body: String,
        prefs: AppPreferences = PreferencesManager(context).preferences.value,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val (channelId, soundUri) = ensureChannel(context, prefs)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_THREAD_ID, threadId)
            putExtra(EXTRA_ADDRESS, address)
        }
        val contentPending = PendingIntent.getActivity(
            context,
            threadId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val markReadIntent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_MARK_READ
            putExtra(EXTRA_THREAD_ID, threadId)
        }
        val markReadPending = PendingIntent.getBroadcast(
            context,
            threadId.toInt() + 50_000,
            markReadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val remoteInput = RemoteInput.Builder(KEY_TEXT_REPLY)
            .setLabel(context.getString(R.string.reply_hint))
            .build()

        val replyIntent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_DIRECT_REPLY
            putExtra(EXTRA_THREAD_ID, threadId)
            putExtra(EXTRA_ADDRESS, address)
        }
        val replyFlags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val replyPending = PendingIntent.getBroadcast(
            context,
            threadId.toInt() + 60_000,
            replyIntent,
            replyFlags,
        )

        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_stat_message,
            context.getString(R.string.action_reply),
            replyPending,
        ).addRemoteInput(remoteInput).build()

        val markReadAction = NotificationCompat.Action.Builder(
            0,
            context.getString(R.string.action_mark_read),
            markReadPending,
        ).build()

        val senderPerson = Person.Builder()
            .setName(senderName.ifBlank { address })
            .build()

        val style = NotificationCompat.MessagingStyle(senderPerson)
            .addMessage(body, System.currentTimeMillis(), senderPerson)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_message)
            .setColor(0xFF14A892.toInt())
            .setContentTitle(senderName.ifBlank { address })
            .setContentText(body)
            .setStyle(style)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(contentPending)
            .addAction(replyAction)
            .addAction(markReadAction)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            if (soundUri != null) {
                builder.setSound(soundUri)
            } else {
                builder.setSilent(true)
            }
        }

        try {
            NotificationManagerCompat.from(context).notify(threadId.toInt(), builder.build())
        } catch (_: SecurityException) {
        }
    }

    fun cancelNotification(context: Context, threadId: Long) {
        try {
            NotificationManagerCompat.from(context).cancel(threadId.toInt())
        } catch (_: Exception) {
        }
    }
}
