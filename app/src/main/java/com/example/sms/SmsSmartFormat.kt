package com.example.sms

/**
 * Formats and parses human-readable SMS fallbacks for reactions (Tapbacks) and inline replies
 * so they work naturally on standard SMS phones and reconstruct into native bubbles when both
 * sides use TO Messages.
 */
object SmsSmartFormat {
    private const val MAX_REACTION_SNIPPET = 24
    private const val MAX_REPLY_SNIPPET = 28

    private val persianReactionRegex = Regex("""^(.{1,4})\s+روی\s+[«"“](.+?)[»"”]\s*$""")
    private val persianGoogleReactionRegex = Regex("""^واکنش\s+(.{1,4})\s+به\s+[«"“](.+?)[»"”]\s*$""")
    private val englishNamedReactionRegex = Regex(
        """^(Loved|Liked|Disliked|Laughed at|Emphasized|Questioned)\s+[“"«](.+?)[”"»]\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val googleMessagesReactionRegex = Regex(
        """^Reacted\s+(.{1,4})\s+to\s+[“"«](.+?)[”"»]\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val englishEmojiReactionRegex = Regex("""^(.{1,4})\s+to\s+[“"«](.+?)[”"»]\s*$""")
    private val replyQuoteRegex = Regex("""^↩\s*[«"“](.+?)[»"”]\s*\r?\n([\s\S]+)$""")
    private val invisibleBidiRegex = Regex("""[\u200B\u200E\u200F\u202A-\u202E\u2066-\u2069]""")

    data class ParsedReaction(val emoji: String, val snippet: String)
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

    fun formatReplySms(replyBody: String, quotedTargetBody: String): String {
        val snippet = compactSnippet(quotedTargetBody, MAX_REPLY_SNIPPET)
        return "↩ «$snippet»\n$replyBody"
    }

    fun parseReaction(body: String): ParsedReaction? {
        val trimmed = body.trim()
        if (trimmed.isEmpty() || trimmed.length > 90) return null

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
        if (s in TapbackEmojis || s == "❤" || s == "‼") return true
        return s.any { ch -> ch.code >= 0x203C }
    }

    private fun matchesSnippet(messageBody: String, rawSnippet: String): Boolean {
        val normalizedBody = compactSnippet(messageBody, 200)
        val cleanSnippet = rawSnippet.removeSuffix("…").removeSuffix("...").trim()
        if (cleanSnippet.isEmpty()) return false
        return normalizedBody.equals(cleanSnippet, ignoreCase = true) ||
            normalizedBody.startsWith(cleanSnippet, ignoreCase = true) ||
            normalizedBody.contains(cleanSnippet, ignoreCase = true)
    }

    /**
     * Reconstructs smart SMS replies and hides raw SMS reaction text bubbles once attached
     * to their target message. If no matching target message is found, the raw text stays
     * visible so no SMS is ever hidden unexpectedly.
     */
    fun processThreadMessages(items: List<SmsMessageItem>): List<SmsMessageItem> {
        if (items.isEmpty()) return items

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

        for (idx in processed.indices) {
            val current = processed[idx]
            // Only hide reaction SMS messages that succeeded or were received (keep failed ones visible for retry!)
            if (current.status == MessageDeliveryStatus.FAILED) continue
            val reaction = parseReaction(current.body) ?: continue

            var matchedIndex = -1
            for (back in idx - 1 downTo 0) {
                if (back in hiddenIndices) continue
                val candidate = processed[back]
                if (matchesSnippet(candidate.body, reaction.snippet)) {
                    matchedIndex = back
                    break
                }
            }

            if (matchedIndex >= 0) {
                val target = processed[matchedIndex]
                // Prefer local Room reaction if explicitly set, otherwise apply SMS reaction
                if (target.reactionEmoji.isNullOrBlank()) {
                    processed[matchedIndex] = target.copy(reactionEmoji = reaction.emoji)
                }
                hiddenIndices.add(idx)
            }
        }

        return processed.filterIndexed { index, _ -> index !in hiddenIndices }
    }
}
