package com.example.sms

import androidx.compose.runtime.Immutable

enum class MessageDeliveryStatus {
    RECEIVED,
    SENDING,
    SENT,
    DELIVERED,
    FAILED,
}

enum class SendEffect(val key: String) {
    NORMAL("normal"),
    SLAM("slam"),
    GENTLE("gentle"),
    CONFETTI("confetti"),
    HEARTS("hearts");

    companion object {
        fun fromKey(key: String?): SendEffect =
            entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

val TapbackEmojis = listOf("❤️", "👍", "👎", "😂", "🔥", "😮", "😢")

val AllReactionEmojis = listOf(
    "❤️", "👍", "👎", "😂", "🔥", "😮", "😢",
    "❤️‍🔥", "🥰", "👏", "🤩", "🥳", "🎉", "🤯",
    "🤔", "😱", "🤬", "😭", "🙏", "👌", "🤝",
    "💯", "✨", "⚡", "💔", "😍", "😘", "🥺",
    "🫡", "🫠", "🤣", "😈", "😇", "🤓", "😎",
    "😴", "🤮", "🤧", "🤡", "💩", "👻", "👽",
    "👾", "🎃", "🙈", "🙉", "🙊", "🕊️", "🐳",
    "🦄", "🍓", "🍌", "🍾", "🏆", "🎯", "💎",
    "🌹", "⛄", "💅", "👀", "✍️", "🤷", "🤦",
    "🖕", "‼️", "❓",
)

@Immutable
data class ContactInfo(
    val name: String,
    val phoneNumber: String,
    val photoUri: String? = null,
    val label: String = "",
)

@Immutable
data class SimCardInfo(
    val subscriptionId: Int,
    val slotIndex: Int,
    val displayName: String,
    val carrierName: String,
) {
    fun preferredDisplayLabel(simPrefix: String = "SIM"): String {
        val disp = displayName.trim()
        val carr = carrierName.trim()
        val isGenericDefault = disp.equals("SIM ${slotIndex + 1}", ignoreCase = true) ||
            disp.equals("SIM${slotIndex + 1}", ignoreCase = true) ||
            disp.equals("Card ${slotIndex + 1}", ignoreCase = true) ||
            disp.equals("$simPrefix ${slotIndex + 1}", ignoreCase = true)
        return when {
            disp.isNotBlank() && !isGenericDefault -> disp
            carr.isNotBlank() -> carr
            disp.isNotBlank() -> disp
            else -> "$simPrefix ${slotIndex + 1}"
        }
    }
}

@Immutable
data class ConversationItem(
    val threadId: Long,
    val address: String,
    val displayName: String,
    val photoUri: String?,
    val snippet: String,
    val timestamp: Long,
    val unreadCount: Int,
    val isPinned: Boolean,
    val pinOrder: Long,
    val isMuted: Boolean,
    val draftText: String,
    val bubbleStyleOverride: String?,
    val preferredSubId: Int,
    val lastMessageOutgoing: Boolean,
    val colorIndex: Int,
    val isKnownContact: Boolean = false,
    val chatBackgroundKey: String? = null,
    val hasCustomAvatar: Boolean = false,
    val hasCustomName: Boolean = false,
    val incomingBubbleStyleOverride: String? = null,
)

@Immutable
data class SmsMessageItem(
    val id: Long,
    val threadId: Long,
    val address: String,
    val body: String,
    val timestamp: Long,
    val isOutgoing: Boolean,
    val status: MessageDeliveryStatus,
    val subId: Int,
    val reactionEmoji: String?,
    val replyToMessageId: Long?,
    val replyToPreview: String?,
    val sendEffect: SendEffect,
    val errorCode: Int = 0,
)
