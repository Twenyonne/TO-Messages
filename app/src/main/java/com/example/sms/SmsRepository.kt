package com.example.sms

import android.Manifest
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.local.MessageMetaEntity
import com.example.data.local.MessagesMetaDao
import com.example.data.local.ThreadMetaEntity
import com.example.ui.theme.AvatarPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

private data class CachedContact(val info: ContactInfo?)

class SmsRepository(
    context: Context,
    private val metaDao: MessagesMetaDao,
) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val contactCache = ConcurrentHashMap<String, CachedContact>()

    fun hasSmsPermissions(): Boolean {
        val read = ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        val send = ContextCompat.checkSelfPermission(appContext, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        val recv = ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
        return read && send && recv
    }

    fun hasContactsPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    fun hasPhoneStatePermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED

    fun isDefaultSmsApp(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = appContext.getSystemService(RoleManager::class.java)
                roleManager?.isRoleHeld(RoleManager.ROLE_SMS) == true
            } else {
                Telephony.Sms.getDefaultSmsPackage(appContext) == appContext.packageName
            }
        } catch (_: Exception) {
            false
        }
    }

    fun observeSmsChanges(): Flow<Long> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                trySend(System.currentTimeMillis())
            }
        }
        try {
            resolver.registerContentObserver(Telephony.Sms.CONTENT_URI, true, observer)
        } catch (e: Exception) {
            Log.w("SmsRepository", "Could not register SMS observer", e)
        }
        trySend(System.currentTimeMillis())
        awaitClose {
            try {
                resolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
            }
        }
    }

    fun getActiveSims(): List<SimCardInfo> {
        if (!hasPhoneStatePermission()) return emptyList()
        return try {
            val subManager = appContext.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
            val list = subManager.activeSubscriptionInfoList ?: return emptyList()
            list.map { info ->
                SimCardInfo(
                    subscriptionId = info.subscriptionId,
                    slotIndex = info.simSlotIndex,
                    displayName = info.displayName?.toString()?.takeIf { it.isNotBlank() } ?: "SIM ${info.simSlotIndex + 1}",
                    carrierName = info.carrierName?.toString()?.takeIf { it.isNotBlank() } ?: "",
                )
            }.sortedBy { it.slotIndex }
        } catch (e: SecurityException) {
            emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getDefaultSmsSubId(): Int {
        return try {
            val id = SubscriptionManager.getDefaultSmsSubscriptionId()
            if (id != SubscriptionManager.INVALID_SUBSCRIPTION_ID) id else -1
        } catch (_: Exception) {
            -1
        }
    }

    suspend fun loadRawConversations(unknownLabel: String): List<RawConversation> = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return@withContext emptyList()
        }

        val bulkContacts = loadAllContactsBySuffix()
        val map = LinkedHashMap<Long, RawConversationBuilder>()
        val projection = arrayOf(
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.READ,
            Telephony.Sms.TYPE,
        )

        try {
            resolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC",
            )?.use { cursor ->
                val threadIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.THREAD_ID)
                val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val readIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.READ)
                val typeIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE)

                while (cursor.moveToNext()) {
                    if (cursor.isNull(threadIdx)) continue
                    val threadId = cursor.getLong(threadIdx)
                    val address = cursor.getString(addrIdx).orEmpty()
                    val body = cursor.getString(bodyIdx).orEmpty()
                    val date = cursor.getLong(dateIdx)
                    val isRead = cursor.getInt(readIdx) == 1
                    val type = cursor.getInt(typeIdx)

                    val existing = map[threadId]
                    if (existing == null) {
                        val isReactionMsg = SmsSmartFormat.parseReaction(body) != null
                        val key = normalizePhoneKey(address)
                        val contact = if (key.length >= 6) bulkContacts[key] else null
                        map[threadId] = RawConversationBuilder(
                            threadId = threadId,
                            address = address.ifBlank { unknownLabel },
                            displayName = contact?.name?.takeIf { it.isNotBlank() } ?: address.ifBlank { unknownLabel },
                            photoUri = contact?.photoUri,
                            snippet = body,
                            timestamp = date,
                            unreadCount = if (!isRead && type == Telephony.Sms.MESSAGE_TYPE_INBOX) 1 else 0,
                            lastMessageOutgoing = type != Telephony.Sms.MESSAGE_TYPE_INBOX,
                            colorIndex = abs((address.ifBlank { threadId.toString() }).hashCode()) % AvatarPalette.size,
                            isKnownContact = contact != null,
                            hasRealSnippet = !isReactionMsg,
                        )
                    } else {
                        // Only parse reaction regex while searching for a non-reaction preview snippet (huge speedup on large inboxes)
                        if (!existing.hasRealSnippet && SmsSmartFormat.parseReaction(body) == null) {
                            existing.snippet = body
                            existing.hasRealSnippet = true
                        }
                        if (!isRead && type == Telephony.Sms.MESSAGE_TYPE_INBOX) {
                            existing.unreadCount += 1
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error loading conversations", e)
        }

        map.values.map { it.build() }
    }

    private fun normalizePhoneKey(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length > 9) digits.takeLast(9) else digits
    }

    private fun loadAllContactsBySuffix(): Map<String, ContactInfo> {
        if (!hasContactsPermission()) return emptyMap()
        val map = HashMap<String, ContactInfo>(256)
        try {
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
                ),
                null,
                null,
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val name = cursor.getString(0).orEmpty()
                    val num = cursor.getString(1).orEmpty()
                    val photo = cursor.getString(2)
                    val key = normalizePhoneKey(num)
                    if (key.length >= 6 && name.isNotBlank() && !map.containsKey(key)) {
                        map[key] = ContactInfo(name = name, phoneNumber = num, photoUri = photo)
                    }
                }
            }
        } catch (_: Exception) {
        }
        return map
    }

    suspend fun searchMessages(query: String, limit: Int = 50): List<MessageSearchResult> = withContext(Dispatchers.IO) {
        val normQuery = normalizeForSearch(query)
        if (normQuery.isEmpty()) return@withContext emptyList()
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return@withContext emptyList()
        }

        val results = ArrayList<MessageSearchResult>(minOf(limit, 32))
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE,
        )

        try {
            resolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
                val threadIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.THREAD_ID)
                val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val typeIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE)

                while (cursor.moveToNext() && results.size < limit) {
                    if (cursor.isNull(threadIdx)) continue
                    val rawBody = cursor.getString(bodyIdx).orEmpty()
                    if (rawBody.isBlank()) continue
                    if (SmsSmartFormat.parseReaction(rawBody) != null) continue
                    val displayBody = SmsSmartFormat.cleanPreviewForList(rawBody)
                    if (!normalizeForSearch(displayBody).contains(normQuery)) continue

                    results.add(
                        MessageSearchResult(
                            messageId = cursor.getLong(idIdx),
                            threadId = cursor.getLong(threadIdx),
                            address = cursor.getString(addrIdx).orEmpty(),
                            body = displayBody,
                            timestamp = cursor.getLong(dateIdx),
                            isOutgoing = cursor.getInt(typeIdx) != Telephony.Sms.MESSAGE_TYPE_INBOX,
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error searching messages", e)
        }
        results
    }

    private fun normalizeForSearch(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw.lowercase()) {
            when (ch) {
                'ي', 'ى' -> sb.append('ی')
                'ك' -> sb.append('ک')
                in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                '\u200B', '\u200E', '\u200F', '\r' -> Unit
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    suspend fun loadMessagesForThread(threadId: Long): List<RawSmsMessage> = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return@withContext emptyList()
        }

        val result = ArrayList<RawSmsMessage>()
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE,
            Telephony.Sms.STATUS,
            Telephony.Sms.SUBSCRIPTION_ID,
        )

        try {
            resolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString()),
                "${Telephony.Sms.DATE} ASC, ${Telephony.Sms._ID} ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
                val threadIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.THREAD_ID)
                val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val typeIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE)
                val statusIdx = cursor.getColumnIndex(Telephony.Sms.STATUS)
                val subIdx = cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)

                while (cursor.moveToNext()) {
                    val type = cursor.getInt(typeIdx)
                    val rawStatus = if (statusIdx >= 0) cursor.getInt(statusIdx) else Telephony.Sms.STATUS_NONE
                    val deliveryStatus = when {
                        type == Telephony.Sms.MESSAGE_TYPE_INBOX -> MessageDeliveryStatus.RECEIVED
                        type == Telephony.Sms.MESSAGE_TYPE_FAILED -> MessageDeliveryStatus.FAILED
                        type == Telephony.Sms.MESSAGE_TYPE_OUTBOX || type == Telephony.Sms.MESSAGE_TYPE_QUEUED -> MessageDeliveryStatus.SENDING
                        rawStatus == Telephony.Sms.STATUS_COMPLETE -> MessageDeliveryStatus.DELIVERED
                        else -> MessageDeliveryStatus.SENT
                    }
                    result.add(
                        RawSmsMessage(
                            id = cursor.getLong(idIdx),
                            threadId = cursor.getLong(threadIdx),
                            address = cursor.getString(addrIdx).orEmpty(),
                            body = cursor.getString(bodyIdx).orEmpty(),
                            timestamp = cursor.getLong(dateIdx),
                            isOutgoing = type != Telephony.Sms.MESSAGE_TYPE_INBOX,
                            status = deliveryStatus,
                            subId = if (subIdx >= 0) cursor.getInt(subIdx) else -1,
                            errorCode = if (deliveryStatus == MessageDeliveryStatus.FAILED) rawStatus else 0,
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error loading messages for thread $threadId", e)
        }

        result
    }

    /**
     * Loads only the newest [limit] messages for [threadId] using an OEM-safe descending scan,
     * returning them in chronological ascending order along with whether older messages exist.
     */
    suspend fun loadMessagesForThreadPaged(
        threadId: Long,
        limit: Int,
    ): Pair<List<RawSmsMessage>, Boolean> = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return@withContext emptyList<RawSmsMessage>() to false
        }

        val target = limit.coerceAtLeast(20)
        val result = ArrayList<RawSmsMessage>(minOf(target, 128))
        var hasMore = false
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE,
            Telephony.Sms.STATUS,
            Telephony.Sms.SUBSCRIPTION_ID,
        )

        try {
            resolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString()),
                "${Telephony.Sms.DATE} DESC, ${Telephony.Sms._ID} DESC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
                val threadIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.THREAD_ID)
                val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val typeIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE)
                val statusIdx = cursor.getColumnIndex(Telephony.Sms.STATUS)
                val subIdx = cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)

                while (cursor.moveToNext()) {
                    if (result.size >= target) {
                        hasMore = true
                        break
                    }
                    val type = cursor.getInt(typeIdx)
                    val rawStatus = if (statusIdx >= 0) cursor.getInt(statusIdx) else Telephony.Sms.STATUS_NONE
                    val deliveryStatus = when {
                        type == Telephony.Sms.MESSAGE_TYPE_INBOX -> MessageDeliveryStatus.RECEIVED
                        type == Telephony.Sms.MESSAGE_TYPE_FAILED -> MessageDeliveryStatus.FAILED
                        type == Telephony.Sms.MESSAGE_TYPE_OUTBOX || type == Telephony.Sms.MESSAGE_TYPE_QUEUED -> MessageDeliveryStatus.SENDING
                        rawStatus == Telephony.Sms.STATUS_COMPLETE -> MessageDeliveryStatus.DELIVERED
                        else -> MessageDeliveryStatus.SENT
                    }
                    result.add(
                        RawSmsMessage(
                            id = cursor.getLong(idIdx),
                            threadId = cursor.getLong(threadIdx),
                            address = cursor.getString(addrIdx).orEmpty(),
                            body = cursor.getString(bodyIdx).orEmpty(),
                            timestamp = cursor.getLong(dateIdx),
                            isOutgoing = type != Telephony.Sms.MESSAGE_TYPE_INBOX,
                            status = deliveryStatus,
                            subId = if (subIdx >= 0) cursor.getInt(subIdx) else -1,
                            errorCode = if (deliveryStatus == MessageDeliveryStatus.FAILED) rawStatus else 0,
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error loading paged messages for thread $threadId", e)
        }

        result.reverse()
        result to hasMore
    }

    suspend fun getOrCreateThreadId(address: String): Long = withContext(Dispatchers.IO) {
        try {
            Telephony.Threads.getOrCreateThreadId(appContext, setOf(address))
        } catch (_: Exception) {
            abs(address.hashCode()).toLong().coerceAtLeast(1L)
        }
    }

    suspend fun resolveContact(address: String): ContactInfo? = withContext(Dispatchers.IO) {
        lookupContact(address)
    }

    private fun lookupContact(address: String): ContactInfo? {
        if (address.isBlank() || !hasContactsPermission()) return null
        contactCache[address]?.let { return it.info }

        var found: ContactInfo? = null
        try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(address),
            )
            resolver.query(
                uri,
                arrayOf(
                    ContactsContract.PhoneLookup.DISPLAY_NAME,
                    ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI,
                ),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    found = ContactInfo(
                        name = cursor.getString(0).orEmpty(),
                        phoneNumber = address,
                        photoUri = cursor.getString(1),
                    )
                }
            }
        } catch (_: Exception) {
        }
        contactCache[address] = CachedContact(found)
        return found
    }

    fun clearContactCache() {
        contactCache.clear()
    }

    suspend fun searchContacts(query: String): List<ContactInfo> = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) return@withContext emptyList()
        val trimmed = query.trim()
        val results = ArrayList<ContactInfo>()
        val seenNumbers = HashSet<String>()

        try {
            val selection = if (trimmed.isNotBlank()) {
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ? OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?"
            } else null
            val args = if (trimmed.isNotBlank()) arrayOf("%$trimmed%", "%$trimmed%") else null

            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
                    ContactsContract.CommonDataKinds.Phone.TYPE,
                    ContactsContract.CommonDataKinds.Phone.LABEL,
                ),
                selection,
                args,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
            )?.use { cursor ->
                var count = 0
                while (cursor.moveToNext() && count < 60) {
                    val name = cursor.getString(0).orEmpty()
                    val number = cursor.getString(1).orEmpty().trim()
                    val normalized = number.replace(Regex("[\\s\\-()]"), "")
                    if (number.isBlank() || !seenNumbers.add(normalized)) continue
                    val photo = cursor.getString(2)
                    val type = cursor.getInt(3)
                    val customLabel = cursor.getString(4)
                    val label = ContactsContract.CommonDataKinds.Phone.getTypeLabel(
                        appContext.resources,
                        type,
                        customLabel,
                    ).toString()
                    results.add(ContactInfo(name = name, phoneNumber = number, photoUri = photo, label = label))
                    count++
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error searching contacts", e)
        }
        results
    }

    private fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    suspend fun sendSms(
        address: String,
        body: String,
        subId: Int = -1,
        replyToMessageId: Long? = null,
        replyToPreview: String? = null,
        sendEffect: SendEffect = SendEffect.NORMAL,
        requestDeliveryReport: Boolean = false,
    ): Result<Long> = withContext(Dispatchers.IO) {
        val rawAddr = normalizeDigits(address.trim())
        // Strip spaces, dashes, parentheses, and invisible Unicode bidi marks on phone numbers.
        val cleanAddress = if (rawAddr.none { it.isLetter() }) {
            rawAddr.replace(Regex("[^0-9+*#]"), "")
        } else {
            rawAddr
        }
        val cleanBody = body.trim()
        if (cleanAddress.isEmpty() || cleanBody.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Empty address or body"))
        }
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            return@withContext Result.failure(SecurityException("SEND_SMS permission not granted"))
        }

        val resolvedSubId = resolveValidSubId(subId)
        var messageId = -1L
        try {
            val threadId = getOrCreateThreadId(cleanAddress)
            val now = System.currentTimeMillis()
            messageId = insertOutgoingMessage(threadId, cleanAddress, cleanBody, now, resolvedSubId)

            if (messageId > 0L && (replyToMessageId != null || sendEffect != SendEffect.NORMAL)) {
                metaDao.upsertMessageMeta(
                    MessageMetaEntity(
                        messageId = messageId,
                        threadId = threadId,
                        replyToMessageId = replyToMessageId,
                        replyToPreview = replyToPreview,
                        sendEffect = sendEffect.key.takeIf { sendEffect != SendEffect.NORMAL },
                    )
                )
            }

            val smsManager = resolveSmsManager(resolvedSubId)
            val parts = smsManager.divideMessage(cleanBody)
            if (parts.isEmpty()) {
                if (messageId > 0L) {
                    markMessageStatus(messageId, Telephony.Sms.MESSAGE_TYPE_FAILED, Telephony.Sms.STATUS_FAILED)
                }
                return@withContext Result.failure(IllegalArgumentException("Message could not be encoded"))
            }

            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val sentIntents = ArrayList<PendingIntent>(parts.size)
            val deliveredIntents = if (requestDeliveryReport) ArrayList<PendingIntent>(parts.size) else null
            val uniqueKey = if (messageId > 0L) messageId else now

            parts.indices.forEach { index ->
                val sentIntent = Intent(appContext, SmsActionReceiver::class.java).apply {
                    action = SmsActionReceiver.ACTION_SMS_SENT
                    data = Uri.parse("tosms://sms/sent/$uniqueKey/$index")
                    putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
                    putExtra(SmsActionReceiver.EXTRA_SUB_ID, resolvedSubId)
                }
                sentIntents.add(PendingIntent.getBroadcast(appContext, 0, sentIntent, flags))

                if (deliveredIntents != null) {
                    val deliveredIntent = Intent(appContext, SmsActionReceiver::class.java).apply {
                        action = SmsActionReceiver.ACTION_SMS_DELIVERED
                        data = Uri.parse("tosms://sms/delivered/$uniqueKey/$index")
                        putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
                        putExtra(SmsActionReceiver.EXTRA_SUB_ID, resolvedSubId)
                    }
                    deliveredIntents.add(PendingIntent.getBroadcast(appContext, 0, deliveredIntent, flags))
                }
            }

            if (parts.size == 1) {
                smsManager.sendTextMessage(
                    cleanAddress,
                    null,
                    cleanBody,
                    sentIntents.first(),
                    deliveredIntents?.first(),
                )
            } else {
                smsManager.sendMultipartTextMessage(
                    cleanAddress,
                    null,
                    parts,
                    sentIntents,
                    deliveredIntents,
                )
            }

            Result.success(threadId)
        } catch (e: Exception) {
            Log.e("SmsRepository", "Failed sending SMS (subId=$resolvedSubId)", e)
            if (messageId > 0L) {
                markMessageStatus(messageId, Telephony.Sms.MESSAGE_TYPE_FAILED, Telephony.Sms.STATUS_FAILED)
            }
            Result.failure(e)
        }
    }

    private fun resolveValidSubId(requestedSubId: Int): Int {
        val activeIds = getActiveSims().map { it.subscriptionId }
        if (activeIds.isNotEmpty()) {
            if (requestedSubId in activeIds) return requestedSubId
            val defId = getDefaultSmsSubId()
            if (defId in activeIds) return defId
            return activeIds.first()
        }
        return if (requestedSubId >= 0) requestedSubId else getDefaultSmsSubId()
    }

    private fun resolveSmsManager(subId: Int): SmsManager {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val base = appContext.getSystemService(SmsManager::class.java)
                if (subId >= 0) base.createForSubscriptionId(subId) else base
            } else {
                @Suppress("DEPRECATION")
                if (subId >= 0) SmsManager.getSmsManagerForSubscriptionId(subId) else SmsManager.getDefault()
            }
        } catch (_: Exception) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                appContext.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        }
    }

    private fun insertOutgoingMessage(
        threadId: Long,
        address: String,
        body: String,
        timestamp: Long,
        subId: Int,
    ): Long {
        if (!isDefaultSmsApp()) return -1L
        return try {
            val values = ContentValues().apply {
                put(Telephony.Sms.THREAD_ID, threadId)
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, timestamp)
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.SEEN, 1)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_OUTBOX)
                if (subId >= 0) {
                    put(Telephony.Sms.SUBSCRIPTION_ID, subId)
                }
            }
            val uri = resolver.insert(Telephony.Sms.CONTENT_URI, values)
            uri?.let { ContentUris.parseId(it) } ?: -1L
        } catch (e: Exception) {
            Log.w("SmsRepository", "Could not insert outgoing SMS (not default app?)", e)
            -1L
        }
    }

    suspend fun insertIncomingSms(
        address: String,
        body: String,
        timestamp: Long,
        subId: Int,
    ): Long = withContext(Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, timestamp)
                put(Telephony.Sms.READ, 0)
                put(Telephony.Sms.SEEN, 0)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
                if (subId >= 0) {
                    put(Telephony.Sms.SUBSCRIPTION_ID, subId)
                }
            }
            resolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
            getOrCreateThreadId(address)
        } catch (e: Exception) {
            Log.e("SmsRepository", "Failed inserting incoming SMS", e)
            getOrCreateThreadId(address)
        }
    }

    suspend fun markMessageStatus(
        messageId: Long,
        type: Int,
        status: Int,
        preserveDelivered: Boolean = false,
    ) = withContext(Dispatchers.IO) {
        if (messageId <= 0L || !isDefaultSmsApp()) return@withContext
        try {
            val uri = ContentUris.withAppendedId(Telephony.Sms.CONTENT_URI, messageId)
            val selection = if (preserveDelivered) {
                "(${Telephony.Sms.STATUS} IS NULL OR ${Telephony.Sms.STATUS} != ${Telephony.Sms.STATUS_COMPLETE})"
            } else {
                null
            }
            val values = ContentValues().apply {
                put(Telephony.Sms.TYPE, type)
                put(Telephony.Sms.STATUS, status)
            }
            resolver.update(uri, values, selection, null)
        } catch (_: Exception) {
        }
    }

    suspend fun markThreadRead(threadId: Long, read: Boolean = true) = withContext(Dispatchers.IO) {
        if (!isDefaultSmsApp()) return@withContext
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, if (read) 1 else 0)
                if (read) put(Telephony.Sms.SEEN, 1)
            }
            resolver.update(
                Telephony.Sms.CONTENT_URI,
                values,
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString()),
            )
        } catch (_: Exception) {
        }
    }

    suspend fun deleteThread(threadId: Long) = withContext(Dispatchers.IO) {
        try {
            if (isDefaultSmsApp()) {
                resolver.delete(
                    Telephony.Sms.CONTENT_URI,
                    "${Telephony.Sms.THREAD_ID} = ?",
                    arrayOf(threadId.toString()),
                )
            }
            metaDao.deleteThreadMeta(threadId)
            metaDao.deleteMessageMetaForThread(threadId)
        } catch (e: Exception) {
            Log.e("SmsRepository", "Failed deleting thread $threadId", e)
        }
    }

    suspend fun deleteMessage(messageId: Long) = withContext(Dispatchers.IO) {
        try {
            if (isDefaultSmsApp() && messageId > 0L) {
                resolver.delete(
                    ContentUris.withAppendedId(Telephony.Sms.CONTENT_URI, messageId),
                    null,
                    null,
                )
            }
            metaDao.deleteMessageMeta(messageId)
        } catch (e: Exception) {
            Log.e("SmsRepository", "Failed deleting message $messageId", e)
        }
    }

    suspend fun togglePinThread(threadId: Long, address: String) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        val nextPinned = !current.isPinned
        metaDao.upsertThreadMeta(
            current.copy(
                address = address.ifBlank { current.address },
                isPinned = nextPinned,
                pinOrder = if (nextPinned) System.currentTimeMillis() else 0L,
            )
        )
    }

    suspend fun toggleMuteThread(threadId: Long, address: String) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        metaDao.upsertThreadMeta(
            current.copy(
                address = address.ifBlank { current.address },
                isMuted = !current.isMuted,
            )
        )
    }

    suspend fun setThreadBubbleOverride(threadId: Long, address: String, styleKey: String?) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        metaDao.upsertThreadMeta(current.copy(address = address, bubbleStyleOverride = styleKey))
    }

    suspend fun setThreadIncomingBubbleOverride(threadId: Long, address: String, styleKey: String?) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        metaDao.upsertThreadMeta(current.copy(address = address, incomingBubbleStyleOverride = styleKey))
    }

    suspend fun clearAllChatBackgroundOverrides() = withContext(Dispatchers.IO) {
        metaDao.clearAllChatBackgroundOverrides()
    }

    suspend fun saveDraft(threadId: Long, address: String, draft: String) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        metaDao.upsertThreadMeta(current.copy(address = address, draftText = draft))
    }

    suspend fun setPreferredSim(threadId: Long, address: String, subId: Int) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        metaDao.upsertThreadMeta(current.copy(address = address, preferredSubId = subId))
    }

    suspend fun setThreadCustomName(threadId: Long, address: String, name: String?) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        val clean = name?.trim()?.takeIf { it.isNotEmpty() }
        metaDao.upsertThreadMeta(current.copy(address = address.ifBlank { current.address }, customName = clean))
    }

    suspend fun setThreadCustomAvatar(threadId: Long, address: String, sourceUri: Uri?) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        val storedPath: String? = if (sourceUri == null) {
            // Delete previous local copy if any
            current.customAvatarUri?.removePrefix("file://")?.let { old ->
                try { java.io.File(old).delete() } catch (_: Exception) {}
            }
            null
        } else {
            try {
                val dir = java.io.File(appContext.filesDir, "avatars").apply { mkdirs() }
                val dest = java.io.File(dir, "thread_${threadId}_${System.currentTimeMillis()}.jpg")
                resolver.openInputStream(sourceUri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                current.customAvatarUri?.removePrefix("file://")?.let { old ->
                    try { java.io.File(old).delete() } catch (_: Exception) {}
                }
                Uri.fromFile(dest).toString()
            } catch (e: Exception) {
                Log.w("SmsRepository", "Failed saving custom avatar", e)
                current.customAvatarUri
            }
        }
        metaDao.upsertThreadMeta(current.copy(address = address.ifBlank { current.address }, customAvatarUri = storedPath))
    }

    suspend fun setThreadChatBackground(threadId: Long, address: String, wallpaperKey: String?) = withContext(Dispatchers.IO) {
        val current = metaDao.getThreadMeta(threadId) ?: ThreadMetaEntity(threadId = threadId, address = address)
        metaDao.upsertThreadMeta(
            current.copy(
                address = address.ifBlank { current.address },
                chatBackgroundKey = wallpaperKey?.takeIf { it.isNotBlank() && it != "default" },
            )
        )
    }

    suspend fun setMessageReaction(messageId: Long, threadId: Long, emoji: String?) = withContext(Dispatchers.IO) {
        val current = metaDao.getMessageMeta(messageId) ?: MessageMetaEntity(messageId = messageId, threadId = threadId)
        val stored = emoji ?: SmsSmartFormat.REMOVED_REACTION_SENTINEL
        metaDao.upsertMessageMeta(current.copy(reactionEmoji = stored))
    }

    suspend fun isThreadMuted(threadId: Long): Boolean = withContext(Dispatchers.IO) {
        metaDao.getThreadMeta(threadId)?.isMuted == true
    }

    data class RawConversation(
        val threadId: Long,
        val address: String,
        val displayName: String,
        val photoUri: String?,
        val snippet: String,
        val timestamp: Long,
        val unreadCount: Int,
        val lastMessageOutgoing: Boolean,
        val colorIndex: Int,
        val isKnownContact: Boolean,
    )

    private data class RawConversationBuilder(
        val threadId: Long,
        val address: String,
        val displayName: String,
        val photoUri: String?,
        var snippet: String,
        val timestamp: Long,
        var unreadCount: Int,
        val lastMessageOutgoing: Boolean,
        val colorIndex: Int,
        val isKnownContact: Boolean,
        var hasRealSnippet: Boolean = true,
    ) {
        fun build() = RawConversation(
            threadId = threadId,
            address = address,
            displayName = displayName,
            photoUri = photoUri,
            snippet = snippet,
            timestamp = timestamp,
            unreadCount = unreadCount,
            lastMessageOutgoing = lastMessageOutgoing,
            colorIndex = colorIndex,
            isKnownContact = isKnownContact,
        )
    }

    data class RawSmsMessage(
        val id: Long,
        val threadId: Long,
        val address: String,
        val body: String,
        val timestamp: Long,
        val isOutgoing: Boolean,
        val status: MessageDeliveryStatus,
        val subId: Int,
        val errorCode: Int = 0,
    )

    data class MessageSearchResult(
        val messageId: Long,
        val threadId: Long,
        val address: String,
        val body: String,
        val timestamp: Long,
        val isOutgoing: Boolean,
    )
}
