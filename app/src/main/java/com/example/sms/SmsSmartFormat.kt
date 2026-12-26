package com.example.sms

/**
 * Formats and parses human-readable SMS fallbacks for reactions (Tapbacks) and inline replies
 * so they work naturally on standard SMS phones and reconstruct into native bubbles when both
 * sides use TO Messages.
 */
object SmsSmartFormat {
    private const val MAX_REACTION_SNIPPET = 24
    private const val MAX_REPLY_SNIPPET = 28

    private val persianReactionRegex = Regex("""^(.{1,12})\s+روی\s+[«"“](.+?)[»"”]\s*$""")
    private val persianGoogleReactionRegex = Regex("""^واکنش\s+(.{1,12})\s+به\s+[«"“](.+?)[»"”]\s*$""")
    private val persianRemoveReactionRegex = Regex("""^حذف(?:\s+واکنش)?\s+(.{1,12}?)\s+از\s+[«"“](.+?)[»"”]\s*$""")
    private val englishNamedReactionRegex = Regex(
        """^(Loved|Liked|Disliked|Laughed at|Emphasized|Questioned)\s+[“"«](.+?)[”"»]\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val englishNamedRemoveRegex = Regex(
        """^Removed\s+(a\s+heart|a\s+like|a\s+dislike|a\s+laugh|an\s+emphasis|a\s+question|reaction)\s+from\s+[“"«](.+?)[”"»]\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val googleMessagesReactionRegex = Regex(
        """^Reacted\s+(.{1,12})\s+to\s+[“"«](.+?)[”"»]\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val englishEmojiReactionRegex = Regex("""^(.{1,12})\s+to\s+[“"«](.+?)[”"»]\s*$""")
    private val englishEmojiRemoveRegex = Regex(
        """^Removed\s+(?:a\s+)?(.{1,12}?)(?:\s+reaction)?\s+from\s+[“"«](.+?)[”"»]\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val replyQuoteRegex = Regex("""^↩\s*[«"“](.+?)[»"”]\s*\r?\n([\s\S]+)$""")
    private val invisibleBidiRegex = Regex("""[\u200B\u200E\u200F\u202A-\u202E\u2066-\u2069]""")

    data class ParsedReaction(
        val emoji: String,
        val snippet: String,
        val isRemoval: Boolean = false,
    )
    data class ParsedReply(val quotedPreview: String, val body: String)

    private fun compactSnippet(raw: String, maxChars: Int): String {
        val singleLine = raw
            .replace(invisibleBidiRegex, "")
            .replace(Regex("""[\r\n]+"""), " ")
            .replace('\u00A0', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
        return if (singleLine.length > maxChars) {
            singleLine.take(maxChars).trimEnd() + "…"
        } else {
            singleLine
        }
    }

    fun formatReactionSms(emoji: String, targetBody: String, isPersian: Boolean): String {
        val snippet = compactSnippet(targetBody, MAX_REACTION_SNIPPET)
        return if (isPersian) {
            "$emoji روی «$snippet»"
        } else {
            when (emoji) {
                "❤️" -> "Loved “$snippet”"
                "👍" -> "Liked “$snippet”"
                "👎" -> "Disliked “$snippet”"
                "😂" -> "Laughed at “$snippet”"
                "‼️" -> "Emphasized “$snippet”"
                "❓" -> "Questioned “$snippet”"
                else -> "$emoji to “$snippet”"
            }
        }
    }

    fun formatRemoveReactionSms(emoji: String, targetBody: String, isPersian: Boolean): String {
        val snippet = compactSnippet(targetBody, MAX_REACTION_SNIPPET)
        return if (isPersian) {
            "حذف $emoji از «$snippet»"
        } else {
            when (emoji) {
                "❤️" -> "Removed a heart from “$snippet”"
                "👍" -> "Removed a like from “$snippet”"
                "👎" -> "Removed a dislike from “$snippet”"
                "😂" -> "Removed a laugh from “$snippet”"
                "‼️" -> "Removed an emphasis from “$snippet”"
                "❓" -> "Removed a question from “$snippet”"
                else -> "Removed $emoji from “$snippet”"
            }
        }
    }

    fun formatReplySms(replyBody: String, quotedTargetBody: String): String {
        val snippet = compactSnippet(quotedTargetBody, MAX_REPLY_SNIPPET)
        return "↩ «$snippet»\n$replyBody"
    }

    fun parseReaction(body: String): ParsedReaction? {
        val trimmed = body.trim()
        if (trimmed.isEmpty() || trimmed.length > 120) return null

        persianRemoveReactionRegex.matchEntire(trimmed)?.let { m ->
            val candidate = m.groupValues[1].trim()
            val snippet = m.groupValues[2].trim()
            if (isLikelyReactionEmoji(candidate) && snippet.isNotEmpty()) {
                return ParsedReaction(normalizeEmoji(candidate), snippet, isRemoval = true)
            }
        }

        englishNamedRemoveRegex.matchEntire(trimmed)?.let { m ->
            val verb = m.groupValues[1].lowercase().replace(Regex("""\s+"""), " ")
            val snippet = m.groupValues[2].trim()
            val emoji = when (verb) {
                "a heart" -> "❤️"
                "a like" -> "👍"
                "a dislike" -> "👎"
                "a laugh" -> "😂"
                "an emphasis" -> "‼️"
                "a question" -> "❓"
                else -> ""
            }
            if (snippet.isNotEmpty()) return ParsedReaction(emoji, snippet, isRemoval = true)
        }

        englishEmojiRemoveRegex.matchEntire(trimmed)?.let { m ->
            val candidate = m.groupValues[1].trim()
            val snippet = m.groupValues[2].trim()
            if (isLikelyReactionEmoji(candidate) && snippet.isNotEmpty()) {
                return ParsedReaction(normalizeEmoji(candidate), snippet, isRemoval = true)
            }
        }

        persianReactionRegex.matchEntire(trimmed)?.let { m ->
            val candidate = m.groupValues[1].trim()
            val snippet = m.groupValues[2].trim()
            if (isLikelyReactionEmoji(candidate) && snippet.isNotEmpty()) {
                return ParsedReaction(normalizeEmoji(candidate), snippet)
            }
        }

        persianGoogleReactionRegex.matchEntire(trimmed)?.let { m ->
            val candidate = m.groupValues[1].trim()
            val snippet = m.groupValues[2].trim()
            if (isLikelyReactionEmoji(candidate) && snippet.isNotEmpty()) {
                return ParsedReaction(normalizeEmoji(candidate), snippet)
            }
        }

        englishNamedReactionRegex.matchEntire(trimmed)?.let { m ->
            val verb = m.groupValues[1].lowercase()
            val snippet = m.groupValues[2].trim()
            val emoji = when (verb) {
                "loved" -> "❤️"
                "liked" -> "👍"
                "disliked" -> "👎"
                "laughed at" -> "😂"
                "emphasized" -> "‼️"
                "questioned" -> "❓"
                else -> return null
            }
            if (snippet.isNotEmpty()) return ParsedReaction(emoji, snippet)
        }

        googleMessagesReactionRegex.matchEntire(trimmed)?.let { m ->
            val candidate = m.groupValues[1].trim()
            val snippet = m.groupValues[2].trim()
            if (isLikelyReactionEmoji(candidate) && snippet.isNotEmpty()) {
                return ParsedReaction(normalizeEmoji(candidate), snippet)
            }
        }

        englishEmojiReactionRegex.matchEntire(trimmed)?.let { m ->
            val candidate = m.groupValues[1].trim()
            val snippet = m.groupValues[2].trim()
            if (isLikelyReactionEmoji(candidate) && snippet.isNotEmpty()) {
                return ParsedReaction(normalizeEmoji(candidate), snippet)
            }
        }

        return null
    }

    fun parseReply(body: String): ParsedReply? {
        val m = replyQuoteRegex.matchEntire(body.trim()) ?: return null
        val quote = m.groupValues[1].trim()
        val actualBody = m.groupValues[2].trim()
        if (quote.isEmpty() || actualBody.isEmpty()) return null
        return ParsedReply(quote, actualBody)
    }

    fun cleanPreviewForList(snippet: String): String {
        parseReply(snippet)?.let { return it.body }
        return snippet
    }

    private fun normalizeEmoji(raw: String): String = when (raw) {
        "❤" -> "❤️"
        "‼" -> "‼️"
        else -> raw
    }

    private fun isLikelyReactionEmoji(s: String): Boolean {
        if (s in TapbackEmojis || s in AllReactionEmojis || s == "❤" || s == "‼") return true
        return s.any { ch -> ch.code >= 0x203C || Character.isHighSurrogate(ch) }
    }

    const val REMOVED_REACTION_SENTINEL = "__to_removed__"

    private fun normalizeForMatch(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw.lowercase()) {
            when (ch) {
                '\u200B', '\u200E', '\u200F', '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
                '\u2066', '\u2067', '\u2068', '\u2069', '\r' -> Unit
                'ي', 'ى', 'ئ' -> sb.append('ی')
                'ك' -> sb.append('ک')
                'أ', 'إ', 'آ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                '\n', '\t', '\u00A0' -> sb.append(' ')
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(Regex("""\s+"""), " ").trim()
    }

    private fun matchesSnippet(messageBody: String, rawSnippet: String): Boolean {
        val normalizedBody = normalizeForMatch(messageBody)
        val cleanSnippet = normalizeForMatch(rawSnippet.removeSuffix("…").removeSuffix("..."))
        if (cleanSnippet.isEmpty()) return false
        return normalizedBody.equals(cleanSnippet, ignoreCase = true) ||
            normalizedBody.startsWith(cleanSnippet, ignoreCase = true) ||
            normalizedBody.contains(cleanSnippet, ignoreCase = true)
    }

    /**
     * Checks whether a paged raw SMS list contains a reaction SMS whose target message
     * isn't present in the currently loaded window (so the ViewModel can expand history once).
     */
    fun hasUnmatchedReaction(rawItems: List<SmsRepository.RawSmsMessage>): Boolean {
        if (rawItems.isEmpty()) return false
        for (idx in rawItems.indices) {
            val current = rawItems[idx]
            if (current.status == MessageDeliveryStatus.FAILED) continue
            val reaction = parseReaction(current.body) ?: continue
            var found = false
            for (back in idx - 1 downTo 0) {
                val candidate = rawItems[back]
                if (parseReaction(candidate.body) != null) continue
                val candidateBody = parseReply(candidate.body)?.body ?: candidate.body
                if (matchesSnippet(candidateBody, reaction.snippet)) {
                    found = true
                    break
                }
            }
            if (!found) return true
        }
        return false
    }

    /**
     * Finds the index of the message referenced by a reply quote (searching backward from [beforeIndex]).
     */
    fun findReplyTargetIndex(
        messages: List<SmsMessageItem>,
        replyToMessageId: Long?,
        replyToPreview: String?,
        beforeIndex: Int,
    ): Int {
        if (replyToMessageId != null && replyToMessageId > 0L) {
            val byId = messages.indexOfFirst { it.id == replyToMessageId }
            if (byId >= 0) return byId
        }
        if (replyToPreview.isNullOrBlank()) return -1
        val upper = (beforeIndex - 1).coerceAtMost(messages.lastIndex)
        for (i in upper downTo 0) {
            if (matchesSnippet(messages[i].body, replyToPreview)) {
                return i
            }
        }
        return -1
    }

    data class ProcessedThread(
        val messages: List<SmsMessageItem>,
        val latestReactionTargetId: Long? = null,
        val latestReactionSmsId: Long? = null,
        val latestReactionIncoming: Boolean = false,
    )

    /**
     * Reconstructs smart SMS replies and hides raw SMS reaction text bubbles once attached
     * to their target message. Newer SMS reactions overwrite older SMS reactions on the
     * same target message, while explicit local Room reactions/removals are preserved.
     */
    fun processThreadMessages(items: List<SmsMessageItem>): List<SmsMessageItem> {
        return processThreadMessagesWithMeta(items, emptySet()).messages
    }

    fun processThreadMessagesWithMeta(
        items: List<SmsMessageItem>,
        localReactionIds: Set<Long>,
    ): ProcessedThread {
        if (items.isEmpty()) return ProcessedThread(items)

        val processed = ArrayList<SmsMessageItem>(items.size)
        val hiddenIndices = HashSet<Int>()

        for (item in items) {
            val parsedReply = parseReply(item.body)
            val cleanedItem = if (parsedReply != null) {
                item.copy(
                    body = parsedReply.body,
                    replyToPreview = item.replyToPreview?.takeIf { it.isNotBlank() } ?: parsedReply.quotedPreview,
                )
            } else {
                item
            }
            processed.add(cleanedItem)
        }

        // Latest SMS reaction per target index (last one chronologically wins)
        val smsReactionByTarget = HashMap<Int, ParsedReaction>()
        var latestTargetId: Long? = null
        var latestSmsId: Long? = null
        var latestIncoming = false

        for (idx in processed.indices) {
            val current = processed[idx]
            // Keep failed outgoing reaction SMS visible so the user can retry/edit/delete them
            if (current.status == MessageDeliveryStatus.FAILED) continue
            val reaction = parseReaction(current.body) ?: continue

            var matchedIndex = -1
            for (back in idx - 1 downTo 0) {
                if (back in hiddenIndices) continue
                val candidate = processed[back]
                if (parseReaction(candidate.body) != null) continue
                if (matchesSnippet(candidate.body, reaction.snippet)) {
                    matchedIndex = back
                    break
                }
            }

            if (matchedIndex >= 0) {
                smsReactionByTarget[matchedIndex] = reaction
                hiddenIndices.add(idx)
                if (!reaction.isRemoval) {
                    latestTargetId = processed[matchedIndex].id
                    latestSmsId = current.id
                    latestIncoming = !current.isOutgoing
                } else if (latestTargetId == processed[matchedIndex].id) {
                    latestTargetId = null
                    latestSmsId = null
                    latestIncoming = false
                }
            }
        }

        for ((targetIdx, reaction) in smsReactionByTarget) {
            val target = processed[targetIdx]
            // Respect explicit local Room selection/removal so toggling/removing never gets stuck
            if (target.id !in localReactionIds) {
                processed[targetIdx] = target.copy(
                    reactionEmoji = if (reaction.isRemoval) REMOVED_REACTION_SENTINEL else reaction.emoji,
                )
            }
        }

        // Clean any internal removal sentinel before exposing to UI
        for (i in processed.indices) {
            if (processed[i].reactionEmoji == REMOVED_REACTION_SENTINEL) {
                processed[i] = processed[i].copy(reactionEmoji = null)
            }
        }

        val visible = processed.filterIndexed { index, _ -> index !in hiddenIndices }
        return ProcessedThread(
            messages = visible,
            latestReactionTargetId = latestTargetId,
            latestReactionSmsId = latestSmsId,
            latestReactionIncoming = latestIncoming,
        )
    }
}
