package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class BubbleStyle(val key: String, val labelEn: String, val labelFa: String) {
    IOS_BLUE("blue", "iOS Blue", "آبی آیفون"),
    SMS_GREEN("green", "Classic Green", "سبز کلاسیک"),
    ROYAL_PURPLE("purple", "Violet Glow", "بنفش سلطنتی"),
    SUNSET_CORAL("coral", "Sunset Rose", "مرجانی غروب"),
    TEAL_OCEAN("teal", "Teal Mint", "فیروزه‌ای"),
    AMBER_GOLD("amber", "Amber Gold", "کهربایی");

    companion object {
        fun fromKey(key: String?): BubbleStyle =
            entries.firstOrNull { it.key == key } ?: SMS_GREEN
    }
}

enum class IncomingBubbleStyle(val key: String, val labelEn: String, val labelFa: String) {
    DEFAULT("default", "Default Gray", "پیش‌فرض"),
    SLATE_MIST("slate", "Slate Mist", "آبی دودی"),
    WARM_SAND("sand", "Warm Sand", "کرم شنی"),
    SOFT_PLUM("plum", "Soft Plum", "یاسی ملایم"),
    SAGE_MINT("sage", "Sage Mint", "سبز نعنایی");

    companion object {
        fun fromKey(key: String?): IncomingBubbleStyle =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

enum class ReceiveChime(val key: String) {
    TRI_TONE("tri_tone"),
    CRYSTAL_NOTE("crystal_note"),
    AURORA("aurora"),
}

data class AppPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val bubbleStyle: BubbleStyle = BubbleStyle.SMS_GREEN,
    val incomingBubbleStyle: IncomingBubbleStyle = IncomingBubbleStyle.DEFAULT,
    val soundsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val receiveChime: ReceiveChime = ReceiveChime.CRYSTAL_NOTE,
    val customSendSoundUri: String? = null,
    val customReceiveSoundUri: String? = null,
    val deliveryReportsEnabled: Boolean = false,
    val sendReactionsAsSms: Boolean = true,
    val includeReplyQuoteSms: Boolean = true,
    val liteBlurEnabled: Boolean = false,
    val defaultChatBackgroundKey: String = "default",
)

class PreferencesManager(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val defaultLiteBlur: Boolean = detectShouldUseLiteBlur(appContext)

    private val _preferences = MutableStateFlow(load())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    private fun load(): AppPreferences {
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
        val themeStr = prefs.getString(KEY_THEME, AppThemeMode.SYSTEM.name)
        val bubbleStr = prefs.getString(KEY_BUBBLE_STYLE, BubbleStyle.SMS_GREEN.key)
        val incomingBubbleStr = prefs.getString(KEY_INCOMING_BUBBLE_STYLE, IncomingBubbleStyle.DEFAULT.key)
        val chimeStr = prefs.getString(KEY_RECEIVE_CHIME, ReceiveChime.CRYSTAL_NOTE.key)
        return AppPreferences(
            language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == themeStr } ?: AppThemeMode.SYSTEM,
            bubbleStyle = BubbleStyle.fromKey(bubbleStr),
            incomingBubbleStyle = IncomingBubbleStyle.fromKey(incomingBubbleStr),
            soundsEnabled = prefs.getBoolean(KEY_SOUNDS_ENABLED, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true),
            receiveChime = ReceiveChime.entries.firstOrNull { it.key == chimeStr } ?: ReceiveChime.CRYSTAL_NOTE,
            customSendSoundUri = prefs.getString(KEY_CUSTOM_SEND_URI, null)?.takeIf { it.isNotBlank() },
            customReceiveSoundUri = prefs.getString(KEY_CUSTOM_RECEIVE_URI, null)?.takeIf { it.isNotBlank() },
            deliveryReportsEnabled = prefs.getBoolean(KEY_DELIVERY_REPORTS, false),
            sendReactionsAsSms = prefs.getBoolean(KEY_SEND_REACTIONS_SMS, true),
            includeReplyQuoteSms = prefs.getBoolean(KEY_INCLUDE_REPLY_QUOTE_SMS, true),
            liteBlurEnabled = prefs.getBoolean(KEY_LITE_BLUR_ENABLED, defaultLiteBlur),
            defaultChatBackgroundKey = prefs.getString(KEY_DEFAULT_CHAT_BACKGROUND, "default") ?: "default",
        )
    }

    private fun update(block: SharedPreferences.Editor.() -> Unit) {
        prefs.edit().apply(block).apply()
        _preferences.value = load()
    }

    fun setLanguage(language: AppLanguage) = update { putString(KEY_LANGUAGE, language.code) }
    fun setThemeMode(mode: AppThemeMode) = update { putString(KEY_THEME, mode.name) }
    fun setBubbleStyle(style: BubbleStyle) = update { putString(KEY_BUBBLE_STYLE, style.key) }
    fun setIncomingBubbleStyle(style: IncomingBubbleStyle) = update { putString(KEY_INCOMING_BUBBLE_STYLE, style.key) }
    fun setSoundsEnabled(enabled: Boolean) = update { putBoolean(KEY_SOUNDS_ENABLED, enabled) }
    fun setHapticsEnabled(enabled: Boolean) = update { putBoolean(KEY_HAPTICS_ENABLED, enabled) }
    fun setReceiveChime(chime: ReceiveChime) = update { putString(KEY_RECEIVE_CHIME, chime.key) }
    fun setCustomSendSoundUri(uri: String?) = update {
        if (uri.isNullOrBlank()) remove(KEY_CUSTOM_SEND_URI) else putString(KEY_CUSTOM_SEND_URI, uri)
    }
    fun setCustomReceiveSoundUri(uri: String?) = update {
        if (uri.isNullOrBlank()) remove(KEY_CUSTOM_RECEIVE_URI) else putString(KEY_CUSTOM_RECEIVE_URI, uri)
    }
    fun setDeliveryReportsEnabled(enabled: Boolean) = update { putBoolean(KEY_DELIVERY_REPORTS, enabled) }
    fun setSendReactionsAsSms(enabled: Boolean) = update { putBoolean(KEY_SEND_REACTIONS_SMS, enabled) }
    fun setIncludeReplyQuoteSms(enabled: Boolean) = update { putBoolean(KEY_INCLUDE_REPLY_QUOTE_SMS, enabled) }
    fun setLiteBlurEnabled(enabled: Boolean) = update { putBoolean(KEY_LITE_BLUR_ENABLED, enabled) }
    fun setDefaultChatBackground(key: String) = update { putString(KEY_DEFAULT_CHAT_BACKGROUND, key) }
    fun resetCustomSounds() = update {
        remove(KEY_CUSTOM_SEND_URI)
        remove(KEY_CUSTOM_RECEIVE_URI)
    }

    companion object {
        private const val PREFS_NAME = "to_messages_prefs"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_BUBBLE_STYLE = "bubble_style"
        private const val KEY_INCOMING_BUBBLE_STYLE = "incoming_bubble_style"
        private const val KEY_SOUNDS_ENABLED = "sounds_enabled"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_RECEIVE_CHIME = "receive_chime"
        private const val KEY_CUSTOM_SEND_URI = "custom_send_uri"
        private const val KEY_CUSTOM_RECEIVE_URI = "custom_receive_uri"
        private const val KEY_DELIVERY_REPORTS = "delivery_reports_enabled"
        private const val KEY_SEND_REACTIONS_SMS = "send_reactions_sms"
        private const val KEY_INCLUDE_REPLY_QUOTE_SMS = "include_reply_quote_sms"
        private const val KEY_LITE_BLUR_ENABLED = "lite_blur_enabled"
        private const val KEY_DEFAULT_CHAT_BACKGROUND = "default_chat_background"

        private fun detectShouldUseLiteBlur(context: Context): Boolean {
            return try {
                val am = context.getSystemService(ActivityManager::class.java)
                val info = ActivityManager.MemoryInfo()
                am?.getMemoryInfo(info)
                val totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
                am?.isLowRamDevice == true || totalGb in 0.1..4.6
            } catch (_: Exception) {
                false
            }
        }
    }
}
