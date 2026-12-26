package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri
import android.util.Log
import com.example.R
import com.example.data.PreferencesManager
import com.example.data.ReceiveChime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class SoundManager(
    context: Context,
    private val preferencesManager: PreferencesManager,
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private val audioAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .setLegacyStreamType(AudioManager.STREAM_NOTIFICATION)
        .build()

    private val loadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val loadedSamples = ConcurrentHashMap<Int, Boolean>()

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile private var sendId: Int = 0
    @Volatile private var triToneId: Int = 0
    @Volatile private var crystalNoteId: Int = 0
    @Volatile private var receivedInChatId: Int = 0
    @Volatile private var auroraId: Int = 0
    @Volatile private var tapbackId: Int = 0

    @Volatile
    private var activePlayer: MediaPlayer? = null

    init {
        // Load SoundPool samples asynchronously off the main thread for faster cold app startup
        loadScope.launch {
            try {
                val pool = SoundPool.Builder()
                    .setMaxStreams(4)
                    .setAudioAttributes(audioAttrs)
                    .build()
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSamples[sampleId] = true
                    }
                }
                soundPool = pool
                sendId = pool.load(appContext, R.raw.snd_send_whoosh, 1)
                triToneId = pool.load(appContext, R.raw.snd_receive_chime, 1)
                crystalNoteId = pool.load(appContext, R.raw.snd_note_ding, 1)
                receivedInChatId = pool.load(appContext, R.raw.snd_received_in_chat, 1)
                auroraId = pool.load(appContext, R.raw.snd_aurora_chime, 1)
                tapbackId = pool.load(appContext, R.raw.snd_tapback_pop, 1)
            } catch (e: Exception) {
                Log.w("SoundManager", "Async SoundPool init failed", e)
            }
        }
    }

    private fun canPlayNotificationAudio(): Boolean {
        if (!preferencesManager.preferences.value.soundsEnabled) return false
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        return ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    fun playSendSound() {
        if (!canPlayNotificationAudio()) return
        val prefs = preferencesManager.preferences.value
        val customUri = prefs.customSendSoundUri
        if (customUri != null && playCustomUri(customUri)) return
        playOrFallback(sendId, R.raw.snd_send_whoosh, 1.0f)
    }

    fun playReceivedInChatSound() {
        if (!canPlayNotificationAudio()) return
        playOrFallback(receivedInChatId, R.raw.snd_received_in_chat, 1.0f)
    }

    fun playReceiveSound(overrideChime: ReceiveChime? = null) {
        if (!canPlayNotificationAudio()) return
        val prefs = preferencesManager.preferences.value
        if (overrideChime == null) {
            val customUri = prefs.customReceiveSoundUri
            if (customUri != null && playCustomUri(customUri)) return
        }
        val chime = overrideChime ?: prefs.receiveChime
        val (stream, rawRes) = when (chime) {
            ReceiveChime.TRI_TONE -> triToneId to R.raw.snd_receive_chime
            ReceiveChime.CRYSTAL_NOTE -> crystalNoteId to R.raw.snd_note_ding
            ReceiveChime.AURORA -> auroraId to R.raw.snd_aurora_chime
        }
        playOrFallback(stream, rawRes, 1.0f)
    }

    fun playTapbackPop() {
        if (!canPlayNotificationAudio()) return
        playOrFallback(tapbackId, R.raw.snd_tapback_pop, 0.85f)
    }

    private fun playOrFallback(sampleId: Int, rawResId: Int, volume: Float) {
        val pool = soundPool
        if (pool != null && sampleId != 0 && loadedSamples[sampleId] == true) {
            val result = pool.play(sampleId, volume, volume, 1, 0, 1.0f)
            if (result != 0) return
        }
        playRawResource(rawResId, volume)
    }

    private fun playRawResource(rawResId: Int, volume: Float) {
        try {
            val afd = appContext.resources.openRawResourceFd(rawResId) ?: return
            releaseActivePlayer()
            activePlayer = MediaPlayer().apply {
                setAudioAttributes(audioAttrs)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(volume, volume)
                setOnCompletionListener { mp ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                    true
                }
                prepare()
                start()
            }
        } catch (e: Exception) {
            Log.w("SoundManager", "Failed playing fallback raw sound", e)
        }
    }

    private fun playCustomUri(uriString: String): Boolean {
        return try {
            releaseActivePlayer()
            activePlayer = MediaPlayer().apply {
                setAudioAttributes(audioAttrs)
                setDataSource(appContext, Uri.parse(uriString))
                setOnCompletionListener { mp ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                    true
                }
                prepare()
                start()
            }
            true
        } catch (e: Exception) {
            Log.w("SoundManager", "Failed playing custom audio URI, falling back", e)
            false
        }
    }

    private fun releaseActivePlayer() {
        try {
            activePlayer?.release()
        } catch (_: Exception) {
        }
        activePlayer = null
    }

    fun release() {
        loadScope.cancel()
        releaseActivePlayer()
        soundPool?.release()
        soundPool = null
    }
}
