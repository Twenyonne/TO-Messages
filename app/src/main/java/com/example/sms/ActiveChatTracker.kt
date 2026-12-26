package com.example.sms

/**
 * Tracks which SMS conversation thread is actively open on screen so incoming SMS
 * plays the subtle in-chat sound (and skips the banner notification) instead of the
 * loud outside-chat chime, matching iPhone Messages behavior.
 */
object ActiveChatTracker {
    @Volatile
    var activeThreadId: Long? = null

    @Volatile
    var isAppInForeground: Boolean = false

    fun isViewingThread(threadId: Long): Boolean =
        isAppInForeground && activeThreadId == threadId
}
