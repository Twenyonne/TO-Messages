package com.example

import com.example.sms.MessageDeliveryStatus
import com.example.sms.SmsMessageItem
import com.example.sms.SmsSmartFormat
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun reactionAddAndRemoveFormattingAndParsing_workInEnglishAndPersian() {
    val addFa = SmsSmartFormat.formatReactionSms("❤️", "سلام خوبی؟", isPersian = true)
    assertEquals("❤️ روی «سلام خوبی؟»", addFa)
    val parsedAddFa = SmsSmartFormat.parseReaction(addFa)
    assertNotNull(parsedAddFa)
    assertFalse(parsedAddFa!!.isRemoval)
    assertEquals("❤️", parsedAddFa.emoji)

    val removeFa = SmsSmartFormat.formatRemoveReactionSms("❤️", "سلام خوبی؟", isPersian = true)
    assertEquals("حذف ❤️ از «سلام خوبی؟»", removeFa)
    val parsedRemoveFa = SmsSmartFormat.parseReaction(removeFa)
    assertNotNull(parsedRemoveFa)
    assertTrue(parsedRemoveFa!!.isRemoval)
    assertEquals("❤️", parsedRemoveFa.emoji)

    val removeEn = SmsSmartFormat.formatRemoveReactionSms("❤️", "Hello there", isPersian = false)
    assertEquals("Removed a heart from “Hello there”", removeEn)
    val parsedRemoveEn = SmsSmartFormat.parseReaction(removeEn)
    assertNotNull(parsedRemoveEn)
    assertTrue(parsedRemoveEn!!.isRemoval)
    assertEquals("❤️", parsedRemoveEn.emoji)

    val thread = listOf(
      SmsMessageItem(id = 1L, threadId = 10L, address = "+98912", body = "سلام خوبی؟", timestamp = 1000L, isOutgoing = false, status = MessageDeliveryStatus.RECEIVED, subId = 1, reactionEmoji = null, replyToMessageId = null, replyToPreview = null, sendEffect = com.example.sms.SendEffect.NORMAL),
      SmsMessageItem(id = 2L, threadId = 10L, address = "+98912", body = addFa, timestamp = 2000L, isOutgoing = true, status = MessageDeliveryStatus.SENT, subId = 1, reactionEmoji = null, replyToMessageId = null, replyToPreview = null, sendEffect = com.example.sms.SendEffect.NORMAL),
      SmsMessageItem(id = 3L, threadId = 10L, address = "+98912", body = removeFa, timestamp = 3000L, isOutgoing = true, status = MessageDeliveryStatus.SENT, subId = 1, reactionEmoji = null, replyToMessageId = null, replyToPreview = null, sendEffect = com.example.sms.SendEffect.NORMAL),
    )
    val processed = SmsSmartFormat.processThreadMessagesWithMeta(thread, emptySet())
    assertEquals(1, processed.messages.size)
    assertNull(processed.messages.first().reactionEmoji)
    assertNull(processed.latestReactionTargetId)
  }

  @Test
  fun simCardPreferredDisplayLabel_prioritizesCustomNameOverCarrier() {
    val renamed = com.example.sms.SimCardInfo(
      subscriptionId = 1,
      slotIndex = 0,
      displayName = "شخصی",
      carrierName = "IR-MCI",
    )
    assertEquals("شخصی", renamed.preferredDisplayLabel("سیم"))

    val genericFallback = com.example.sms.SimCardInfo(
      subscriptionId = 2,
      slotIndex = 1,
      displayName = "SIM 2",
      carrierName = "MTN Irancell",
    )
    assertEquals("MTN Irancell", genericFallback.preferredDisplayLabel("سیم"))

    val noCarrier = com.example.sms.SimCardInfo(
      subscriptionId = 3,
      slotIndex = 0,
      displayName = "",
      carrierName = "",
    )
    assertEquals("سیم 1", noCarrier.preferredDisplayLabel("سیم"))
  }
}
