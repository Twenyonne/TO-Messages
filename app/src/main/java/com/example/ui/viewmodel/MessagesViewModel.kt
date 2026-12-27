package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.AppPreferences
import com.example.data.BubbleStyle
import com.example.data.IncomingBubbleStyle
import com.example.data.ReceiveChime
import com.example.data.local.CachedConversationEntity
import com.example.data.local.MessageMetaEntity
import com.example.data.local.ScheduledMessageEntity
import com.example.data.local.ThreadMetaEntity
import com.example.sms.ContactInfo
import com.example.sms.ConversationItem
import com.example.sms.SendEffect
import com.example.sms.SimCardInfo
import com.example.sms.SmsMessageItem
import com.example.sms.SmsNotificationHelper
import com.example.sms.SmsRepository
import com.example.sms.SmsScheduler
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Conversations : AppScreen
    data object Filters : AppScreen
    data class Chat(
        val threadId: Long,
        val address: String,
        val initialName: String? = null,
        val initialHighlightMessageId: Long? = null,
        val initialSearchQuery: String? = null,
    ) : AppScreen
    data object NewMessage : AppScreen
    data class ContactInfoView(val threadId: Long, val address: String) : AppScreen
    data object Settings : AppScreen
}

data class MessageSearchResultItem(
    val messageId: Long,
    val threadId: Long,
    val address: String,
    val displayName: String,
    val photoUri: String?,
    val colorIndex: Int,
    val body: String,
    val timestamp: Long,
    val isOutgoing: Boolean,
)

enum class ConversationFilter { ALL, UNREAD, KNOWN, UNKNOWN, PINNED }

@OptIn(ExperimentalCoroutinesApi::class)
class MessagesViewModel(
    private val container: AppContainer,
) : ViewModel() {
    private val smsRepo = container.smsRepository
    private val metaDao = container.database.messagesMetaDao()
    val preferencesManager = container.preferencesManager
    val soundManager = container.soundManager
    val hapticManager = container.hapticManager

    val preferences: StateFlow<AppPreferences> = preferencesManager.preferences

    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Conversations))
    val screenStack: StateFlow<List<AppScreen>> = _screenStack.asStateFlow()
    val currentScreen: StateFlow<AppScreen> = _screenStack
        .map { it.lastOrNull() ?: AppScreen.Conversations }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppScreen.Conversations)

    private val _hasSmsPermissions = MutableStateFlow(smsRepo.hasSmsPermissions())
    val hasSmsPermissions: StateFlow<Boolean> = _hasSmsPermissions.asStateFlow()

    private val _hasContactsPermission = MutableStateFlow(smsRepo.hasContactsPermission())
    val hasContactsPermission: StateFlow<Boolean> = _hasContactsPermission.asStateFlow()

    private val _isDefaultSmsApp = MutableStateFlow(smsRepo.isDefaultSmsApp())
    val isDefaultSmsApp: StateFlow<Boolean> = _isDefaultSmsApp.asStateFlow()

    private val _activeSims = MutableStateFlow<List<SimCardInfo>>(emptyList())
    val activeSims: StateFlow<List<SimCardInfo>> = _activeSims.asStateFlow()

    private val _defaultSmsSubId = MutableStateFlow(-1)
    val defaultSmsSubId: StateFlow<Int> = _defaultSmsSubId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filter = MutableStateFlow(ConversationFilter.ALL)
    val filter: StateFlow<ConversationFilter> = _filter.asStateFlow()

    private val _refreshTick = MutableStateFlow(0L)

    private val _activeThreadId = MutableStateFlow<Long?>(null)

    private val _contactSearchResults = MutableStateFlow<List<ContactInfo>>(emptyList())
    val contactSearchResults: StateFlow<List<ContactInfo>> = _contactSearchResults.asStateFlow()

    private val _activeEffect = MutableStateFlow<SendEffect?>(null)
    val activeEffect: StateFlow<SendEffect?> = _activeEffect.asStateFlow()

    private val _sendError = MutableStateFlow<String?>(null)
    val sendError: StateFlow<String?> = _sendError.asStateFlow()

    private val _isConversationsLoaded = MutableStateFlow(false)
    val isConversationsLoaded: StateFlow<Boolean> = _isConversationsLoaded.asStateFlow()

    private val _isMessagesLoaded = MutableStateFlow(false)
    val isMessagesLoaded: StateFlow<Boolean> = _isMessagesLoaded.asStateFlow()

    private val _messagePageLimit = MutableStateFlow(INITIAL_MESSAGE_PAGE_SIZE)
    private val _hasOlderMessages = MutableStateFlow(false)
    val hasOlderMessages: StateFlow<Boolean> = _hasOlderMessages.asStateFlow()

    private data class ThreadCacheEntry(
        val messages: List<SmsMessageItem>,
        val hasMore: Boolean,
        val loadedLimit: Int,
    )

    private val _cachedConversations = MutableStateFlow<List<SmsRepository.RawConversation>>(emptyList())
    private val _postOpenHydrationJob = kotlinx.coroutines.flow.MutableStateFlow<Job?>(null)
    private val cacheLock = Any()
    private val threadMessagesCache = object : LinkedHashMap<Long, ThreadCacheEntry>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, ThreadCacheEntry>?): Boolean {
            return size > 16
        }
    }
    @Volatile
    private var didWarmTopThreads = false

    init {
        // Hydrate SIM info & cached conversation list asynchronously off main thread for fastest cold startup
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _activeSims.value = smsRepo.getActiveSims()
                _defaultSmsSubId.value = smsRepo.getDefaultSmsSubId()
            } catch (_: Exception) {
            }
            try {
                val cached = metaDao.getCachedConversations().map { row ->
                    SmsRepository.RawConversation(
                        threadId = row.threadId,
                        address = row.address,
                        displayName = row.displayName,
                        photoUri = row.photoUri,
                        snippet = row.snippet,
                        timestamp = row.timestamp,
                        unreadCount = row.unreadCount,
                        lastMessageOutgoing = row.lastMessageOutgoing,
                        colorIndex = row.colorIndex,
                        isKnownContact = row.isKnownContact,
                    )
                }
                if (cached.isNotEmpty()) {
                    _cachedConversations.value = cached
                    _isConversationsLoaded.value = true
                    warmTopThreadsOnce(cached.take(5).map { it.threadId })
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun warmTopThreadsOnce(threadIds: List<Long>) {
        if (didWarmTopThreads || threadIds.isEmpty()) return
        didWarmTopThreads = true
        viewModelScope.launch(Dispatchers.IO) {
            for (tid in threadIds) {
                val alreadyCached = synchronized(cacheLock) { threadMessagesCache.containsKey(tid) }
                if (alreadyCached) continue
                try {
                    var limit = INITIAL_MESSAGE_PAGE_SIZE
                    var (rawList, hasMore) = smsRepo.loadMessagesForThreadPaged(tid, limit)
                    if (hasMore && com.example.sms.SmsSmartFormat.hasUnmatchedReaction(rawList)) {
                        limit = FULL_HISTORY_LIMIT
                        val expanded = smsRepo.loadMessagesForThreadPaged(tid, FULL_HISTORY_LIMIT)
                        rawList = expanded.first
                        hasMore = expanded.second
                    }
                    val metaList = metaDao.observeMessageMetaForThreadOnce(tid)
                    val processed = buildProcessedMessages(rawList, metaList)
                    synchronized(cacheLock) {
                        if (!threadMessagesCache.containsKey(tid)) {
                            threadMessagesCache[tid] = ThreadCacheEntry(processed, hasMore, limit)
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun buildProcessedMessages(
        rawList: List<SmsRepository.RawSmsMessage>,
        metaList: List<MessageMetaEntity>,
    ): List<SmsMessageItem> {
        val metaMap = metaList.associateBy { it.messageId }
        val localReactionIds = metaList
            .filter { !it.reactionEmoji.isNullOrBlank() }
            .mapTo(HashSet()) { it.messageId }
        val mapped = rawList.map { raw ->
            val meta = metaMap[raw.id]
            SmsMessageItem(
                id = raw.id,
                threadId = raw.threadId,
                address = raw.address,
                body = raw.body,
                timestamp = raw.timestamp,
                isOutgoing = raw.isOutgoing,
                status = raw.status,
                subId = raw.subId,
                reactionEmoji = meta?.reactionEmoji,
                replyToMessageId = meta?.replyToMessageId,
                replyToPreview = meta?.replyToPreview,
                sendEffect = SendEffect.fromKey(meta?.sendEffect),
                errorCode = raw.errorCode,
            )
        }
        return com.example.sms.SmsSmartFormat.processThreadMessagesWithMeta(mapped, localReactionIds).messages
    }

    private val smsSignal = combine(
        smsRepo.observeSmsChanges(),
        _refreshTick,
        _hasSmsPermissions,
    ) { ts, tick, _ -> ts + tick }

    // Only reload SMS conversations when language changes — NOT on theme, sound, haptic, or blur toggles!
    private val languageFlow = preferences.map { it.language }.distinctUntilChanged()

    private val liveRawConversations: StateFlow<List<SmsRepository.RawConversation>> = combine(
        smsSignal,
        _hasContactsPermission,
        languageFlow,
    ) { _, _, lang ->
        val unknown = if (lang == AppLanguage.PERSIAN) "ناشناس" else "Unknown"
        val loaded = smsRepo.loadRawConversations(unknown)
        _isConversationsLoaded.value = true
        // Persist lightweight snapshot for instant next cold launch
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snapshot = loaded.take(250).map { raw ->
                    CachedConversationEntity(
                        threadId = raw.threadId,
                        address = raw.address,
                        displayName = raw.displayName,
                        photoUri = raw.photoUri,
                        snippet = raw.snippet,
                        timestamp = raw.timestamp,
                        unreadCount = raw.unreadCount,
                        lastMessageOutgoing = raw.lastMessageOutgoing,
                        colorIndex = raw.colorIndex,
                        isKnownContact = raw.isKnownContact,
                    )
                }
                metaDao.clearCachedConversations()
                if (snapshot.isNotEmpty()) {
                    metaDao.insertCachedConversations(snapshot)
                }
            } catch (_: Exception) {
            }
        }
        loaded
    }.flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val rawConversations = combine(
        liveRawConversations,
        _cachedConversations,
    ) { live, cached ->
        live.ifEmpty { cached }
    }

    val conversations: StateFlow<List<ConversationItem>> = combine(
        rawConversations,
        metaDao.observeAllThreadMeta(),
    ) { rawList, metaList ->
        val metaMap = metaList.associateBy { it.threadId }
        rawList.map { raw ->
            val meta = metaMap[raw.threadId]
            val customName = meta?.customName?.takeIf { it.isNotBlank() }
            val customAvatar = meta?.customAvatarUri?.takeIf { it.isNotBlank() }
            ConversationItem(
                threadId = raw.threadId,
                address = raw.address,
                displayName = customName ?: raw.displayName,
                photoUri = customAvatar ?: raw.photoUri,
                snippet = com.example.sms.SmsSmartFormat.cleanPreviewForList(raw.snippet),
                timestamp = raw.timestamp,
                unreadCount = raw.unreadCount,
                isPinned = meta?.isPinned == true,
                pinOrder = meta?.pinOrder ?: 0L,
                isMuted = meta?.isMuted == true,
                draftText = meta?.draftText.orEmpty(),
                bubbleStyleOverride = meta?.bubbleStyleOverride,
                preferredSubId = meta?.preferredSubId ?: -1,
                lastMessageOutgoing = raw.lastMessageOutgoing,
                colorIndex = raw.colorIndex,
                isKnownContact = raw.isKnownContact,
                chatBackgroundKey = meta?.chatBackgroundKey,
                hasCustomAvatar = customAvatar != null,
                hasCustomName = customName != null,
                incomingBubbleStyleOverride = meta?.incomingBubbleStyleOverride,
            )
        }.sortedWith(
            compareByDescending<ConversationItem> { it.isPinned }
                .thenByDescending { if (it.isPinned) it.pinOrder else 0L }
                .thenByDescending { it.timestamp }
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private data class RawThreadBatch(
        val threadId: Long?,
        val rawList: List<SmsRepository.RawSmsMessage>,
        val hasMore: Boolean,
        val effectiveLimit: Int,
    )

    private data class MetaThreadBatch(
        val threadId: Long?,
        val metaList: List<MessageMetaEntity>?,
    )

    private val activeRawBatch: StateFlow<RawThreadBatch> = combine(
        _activeThreadId,
        smsSignal,
        _messagePageLimit,
    ) { threadId, _, pageLimit ->
        if (threadId == null || threadId <= 0L) {
            RawThreadBatch(threadId, emptyList(), false, pageLimit)
        } else {
            var effectiveLimit = pageLimit
            var (list, hasMore) = smsRepo.loadMessagesForThreadPaged(threadId, pageLimit)
            // Defer full-history scan until after initial chat open animation settles (pageLimit > FAST_OPEN_PAGE_SIZE)
            if (pageLimit > FAST_OPEN_PAGE_SIZE &&
                hasMore &&
                pageLimit < FULL_HISTORY_LIMIT &&
                com.example.sms.SmsSmartFormat.hasUnmatchedReaction(list)
            ) {
                effectiveLimit = FULL_HISTORY_LIMIT
                val expanded = smsRepo.loadMessagesForThreadPaged(threadId, FULL_HISTORY_LIMIT)
                list = expanded.first
                hasMore = expanded.second
            }
            RawThreadBatch(threadId, list, hasMore, effectiveLimit)
        }
    }.flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RawThreadBatch(null, emptyList(), false, INITIAL_MESSAGE_PAGE_SIZE))

    private val activeMetaBatch: StateFlow<MetaThreadBatch> = _activeThreadId
        .flatMapLatest { threadId ->
            if (threadId == null || threadId <= 0L) {
                flowOf(MetaThreadBatch(threadId, emptyList()))
            } else {
                flow {
                    // Sentinel until Room returns the real meta rows for this exact threadId (prevents reaction scroll race)
                    emit(MetaThreadBatch(threadId, null))
                    metaDao.observeMessageMetaForThread(threadId).collect { list ->
                        emit(MetaThreadBatch(threadId, list))
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MetaThreadBatch(null, null))

    val activeMessages: StateFlow<List<SmsMessageItem>> = combine(
        activeRawBatch,
        activeMetaBatch,
        _activeThreadId,
    ) { rawBatch, metaBatch, activeId ->
        if (activeId == null || activeId <= 0L) {
            _hasOlderMessages.value = false
            _isMessagesLoaded.value = true
            return@combine emptyList()
        }

        // Wait until BOTH SMS raw rows AND Room meta rows belong to activeId — never emit partial reactionless data!
        if (rawBatch.threadId != activeId || metaBatch.threadId != activeId || metaBatch.metaList == null) {
            val cached = synchronized(cacheLock) { threadMessagesCache[activeId] }
            return@combine if (cached != null) {
                _hasOlderMessages.value = cached.hasMore
                _isMessagesLoaded.value = true
                cached.messages
            } else {
                emptyList()
            }
        }

        val processed = buildProcessedMessages(rawBatch.rawList, metaBatch.metaList)
        synchronized(cacheLock) {
            threadMessagesCache[activeId] = ThreadCacheEntry(processed, rawBatch.hasMore, rawBatch.effectiveLimit)
        }
        _hasOlderMessages.value = rawBatch.hasMore
        _isMessagesLoaded.value = true
        processed
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeScheduledMessages: StateFlow<List<ScheduledMessageEntity>> = _activeThreadId
        .flatMapLatest { threadId ->
            if (threadId == null || threadId <= 0L) flowOf(emptyList())
            else metaDao.observeScheduledForThread(threadId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeThreadMeta: StateFlow<ThreadMetaEntity?> = combine(
        _activeThreadId,
        metaDao.observeAllThreadMeta(),
    ) { threadId, all ->
        if (threadId == null) null else all.firstOrNull { it.threadId == threadId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun refreshPermissionsAndRole() {
        _hasSmsPermissions.value = smsRepo.hasSmsPermissions()
        _hasContactsPermission.value = smsRepo.hasContactsPermission()
        _isDefaultSmsApp.value = smsRepo.isDefaultSmsApp()
        _activeSims.value = smsRepo.getActiveSims()
        _defaultSmsSubId.value = smsRepo.getDefaultSmsSubId()
        smsRepo.clearContactCache()
        _refreshTick.value += 1
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: ConversationFilter) {
        _filter.value = filter
    }

    val messageSearchResults: StateFlow<List<MessageSearchResultItem>> = combine(
        _searchQuery,
        conversations,
        _refreshTick,
    ) { q, convos, _ -> q.trim() to convos }
        .flatMapLatest { (q, convos) ->
            if (q.isEmpty()) {
                flowOf(emptyList())
            } else {
                kotlinx.coroutines.flow.flow {
                    kotlinx.coroutines.delay(140)
                    val convoMap = convos.associateBy { it.threadId }
                    val hits = smsRepo.searchMessages(q, limit = 50)
                    emit(
                        hits.map { hit ->
                            val c = convoMap[hit.threadId]
                            MessageSearchResultItem(
                                messageId = hit.messageId,
                                threadId = hit.threadId,
                                address = hit.address.ifBlank { c?.address.orEmpty() },
                                displayName = c?.displayName ?: hit.address.ifBlank { "Unknown" },
                                photoUri = c?.photoUri,
                                colorIndex = c?.colorIndex ?: kotlin.math.abs(hit.address.hashCode()),
                                body = hit.body,
                                timestamp = hit.timestamp,
                                isOutgoing = hit.isOutgoing,
                            )
                        }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun openConversation(threadId: Long, address: String, initialName: String? = null, context: android.content.Context) {
        openConversationAtMessage(
            threadId = threadId,
            address = address,
            initialName = initialName,
            messageId = null,
            highlightQuery = null,
            context = context,
        )
    }

    fun openConversationAtMessage(
        threadId: Long,
        address: String,
        initialName: String? = null,
        messageId: Long? = null,
        highlightQuery: String? = null,
        context: android.content.Context,
    ) {
        _postOpenHydrationJob.value?.cancel()
        val cachedEntry = synchronized(cacheLock) { threadMessagesCache[threadId] }
        if (_activeThreadId.value != threadId && cachedEntry == null) {
            _isMessagesLoaded.value = false
            _hasOlderMessages.value = false
        }
        val isSearchJump = messageId != null || !highlightQuery.isNullOrBlank()
        // Never shrink a cached thread down to 32 (prevents visible 90->32->90 bounce); only use fast 32-item slice on uncached cold opens
        _messagePageLimit.value = when {
            isSearchJump -> FULL_HISTORY_LIMIT
            cachedEntry != null -> cachedEntry.loadedLimit.coerceAtLeast(INITIAL_MESSAGE_PAGE_SIZE)
            else -> FAST_OPEN_PAGE_SIZE
        }
        _activeThreadId.value = threadId
        com.example.sms.ActiveChatTracker.activeThreadId = threadId
        _screenStack.value = listOf(
            AppScreen.Conversations,
            AppScreen.Chat(
                threadId = threadId,
                address = address,
                initialName = initialName,
                initialHighlightMessageId = messageId,
                initialSearchQuery = highlightQuery,
            )
        )
        hapticManager.tapLight()
        if (!isSearchJump && cachedEntry == null) {
            _postOpenHydrationJob.value = viewModelScope.launch {
                delay(320)
                if (_activeThreadId.value == threadId && _messagePageLimit.value < INITIAL_MESSAGE_PAGE_SIZE) {
                    _messagePageLimit.value = INITIAL_MESSAGE_PAGE_SIZE
                }
            }
        }
        val hadUnread = (conversations.value.firstOrNull { it.threadId == threadId }?.unreadCount ?: 0) > 0
        viewModelScope.launch(Dispatchers.IO) {
            if (hadUnread) {
                smsRepo.markThreadRead(threadId, true)
                delay(380)
                _refreshTick.value += 1
            } else {
                smsRepo.markThreadRead(threadId, true)
            }
            SmsNotificationHelper.cancelNotification(context, threadId)
        }
    }

    fun openFilters() {
        if (_screenStack.value.lastOrNull() is AppScreen.Filters) return
        _screenStack.value = _screenStack.value + AppScreen.Filters
        hapticManager.tapLight()
    }

    fun selectFilterFromHub(newFilter: ConversationFilter) {
        _filter.value = newFilter
        _screenStack.value = listOf(AppScreen.Conversations)
        hapticManager.tapLight()
    }

    fun openConversationByAddress(address: String, initialName: String? = null, context: android.content.Context) {
        val clean = address.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val threadId = smsRepo.getOrCreateThreadId(clean)
            openConversation(threadId, clean, initialName, context)
        }
    }

    fun openNewMessage() {
        if (_screenStack.value.lastOrNull() is AppScreen.NewMessage) return
        _screenStack.value = _screenStack.value + AppScreen.NewMessage
        searchContacts("")
        hapticManager.tapLight()
    }

    fun openSettings() {
        if (_screenStack.value.lastOrNull() is AppScreen.Settings) return
        _screenStack.value = _screenStack.value + AppScreen.Settings
        hapticManager.tapLight()
    }

    fun openContactInfo(threadId: Long, address: String) {
        val top = _screenStack.value.lastOrNull()
        if (top is AppScreen.ContactInfoView && top.threadId == threadId) return
        _screenStack.value = _screenStack.value + AppScreen.ContactInfoView(threadId, address)
        hapticManager.tapLight()
    }

    fun navigateBack() {
        val current = _screenStack.value
        if (current.size > 1) {
            val updated = current.dropLast(1)
            _screenStack.value = updated
            if (updated.lastOrNull() is AppScreen.Conversations) {
                _activeThreadId.value = null
                com.example.sms.ActiveChatTracker.activeThreadId = null
            }
        }
    }

    fun searchContacts(query: String) {
        viewModelScope.launch {
            _contactSearchResults.value = smsRepo.searchContacts(query)
        }
    }

    fun sendMessage(
        address: String,
        body: String,
        threadId: Long,
        subId: Int = -1,
        replyToMessageId: Long? = null,
        replyToPreview: String? = null,
        effect: SendEffect = SendEffect.NORMAL,
    ) {
        if (body.isBlank() || address.isBlank()) return
        val prefs = preferences.value
        val wireBody = if (prefs.includeReplyQuoteSms && !replyToPreview.isNullOrBlank()) {
            com.example.sms.SmsSmartFormat.formatReplySms(body, replyToPreview)
        } else {
            body
        }
        viewModelScope.launch {
            val result = smsRepo.sendSms(
                address = address,
                body = wireBody,
                subId = subId,
                replyToMessageId = replyToMessageId,
                replyToPreview = replyToPreview,
                sendEffect = effect,
                requestDeliveryReport = prefs.deliveryReportsEnabled,
            )
            result.onSuccess { resolvedThreadId ->
                soundManager.playSendSound()
                hapticManager.tapSend()
                if (effect == SendEffect.CONFETTI || effect == SendEffect.HEARTS || effect == SendEffect.SLAM) {
                    _activeEffect.value = effect
                }
                smsRepo.saveDraft(resolvedThreadId, address, "")
                if (_activeThreadId.value != resolvedThreadId) {
                    _activeThreadId.value = resolvedThreadId
                }
                _refreshTick.value += 1
            }.onFailure { err ->
                _sendError.value = err.message ?: "Failed to send SMS"
            }
        }
    }

    fun clearActiveEffect() {
        _activeEffect.value = null
    }

    fun clearSendError() {
        _sendError.value = null
    }

    fun saveDraft(threadId: Long, address: String, text: String) {
        viewModelScope.launch {
            smsRepo.saveDraft(threadId, address, text)
        }
    }

    fun togglePin(threadId: Long, address: String) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.togglePinThread(threadId, address)
        }
    }

    fun toggleMute(threadId: Long, address: String) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.toggleMuteThread(threadId, address)
        }
    }

    fun setThreadBubbleOverride(threadId: Long, address: String, styleKey: String?) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.setThreadBubbleOverride(threadId, address, styleKey)
        }
    }

    fun setThreadIncomingBubbleOverride(threadId: Long, address: String, styleKey: String?) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.setThreadIncomingBubbleOverride(threadId, address, styleKey)
        }
    }

    fun setPreferredSim(threadId: Long, address: String, subId: Int) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.setPreferredSim(threadId, address, subId)
        }
    }

    fun setThreadCustomName(threadId: Long, address: String, name: String?) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.setThreadCustomName(threadId, address, name)
        }
    }

    fun setThreadCustomAvatar(threadId: Long, address: String, sourceUri: android.net.Uri?) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.setThreadCustomAvatar(threadId, address, sourceUri)
        }
    }

    fun setThreadChatBackground(threadId: Long, address: String, wallpaperKey: String?) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.setThreadChatBackground(threadId, address, wallpaperKey)
        }
    }

    fun setDefaultChatBackground(wallpaperKey: String) {
        hapticManager.tapLight()
        preferencesManager.setDefaultChatBackground(wallpaperKey)
        viewModelScope.launch {
            smsRepo.clearAllChatBackgroundOverrides()
        }
    }

    fun markThreadRead(threadId: Long, read: Boolean) {
        hapticManager.tapLight()
        viewModelScope.launch {
            smsRepo.markThreadRead(threadId, read)
            _refreshTick.value += 1
        }
    }

    fun deleteThread(threadId: Long, returnHome: Boolean = false) {
        hapticManager.tapHeavy()
        viewModelScope.launch {
            smsRepo.deleteThread(threadId)
            _refreshTick.value += 1
            if (returnHome) {
                _activeThreadId.value = null
                com.example.sms.ActiveChatTracker.activeThreadId = null
                _screenStack.value = listOf(AppScreen.Conversations)
            }
        }
    }

    fun deleteThreads(threadIds: Set<Long>) {
        hapticManager.tapHeavy()
        viewModelScope.launch {
            threadIds.forEach { smsRepo.deleteThread(it) }
            _refreshTick.value += 1
        }
    }

    fun deleteMessage(messageId: Long) {
        hapticManager.tapHeavy()
        viewModelScope.launch {
            smsRepo.deleteMessage(messageId)
            _refreshTick.value += 1
        }
    }

    fun toggleReaction(
        messageId: Long,
        threadId: Long,
        emoji: String,
        targetBody: String = "",
        address: String = "",
        subId: Int = -1,
        currentReaction: String? = null,
    ) {
        soundManager.playTapbackPop()
        hapticManager.tapSend()
        val prefs = preferences.value
        val isAdding = currentReaction != emoji
        val nextReaction = if (isAdding) emoji else null
        val isSenderIdOnly = address.any { it.isLetter() }
        viewModelScope.launch {
            smsRepo.setMessageReaction(messageId, threadId, nextReaction)
            if (prefs.sendReactionsAsSms && address.isNotBlank() && targetBody.isNotBlank() && !isSenderIdOnly) {
                val reactionText = if (isAdding) {
                    com.example.sms.SmsSmartFormat.formatReactionSms(
                        emoji = emoji,
                        targetBody = targetBody,
                        isPersian = prefs.language == AppLanguage.PERSIAN,
                    )
                } else {
                    com.example.sms.SmsSmartFormat.formatRemoveReactionSms(
                        emoji = emoji,
                        targetBody = targetBody,
                        isPersian = prefs.language == AppLanguage.PERSIAN,
                    )
                }
                smsRepo.sendSms(
                    address = address,
                    body = reactionText,
                    subId = subId,
                    requestDeliveryReport = prefs.deliveryReportsEnabled,
                )
                _refreshTick.value += 1
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        hapticManager.tapLight()
        preferencesManager.setLanguage(language)
    }

    fun setThemeMode(mode: AppThemeMode) {
        hapticManager.tapLight()
        preferencesManager.setThemeMode(mode)
    }

    fun setBubbleStyle(style: BubbleStyle) {
        hapticManager.tapLight()
        preferencesManager.setBubbleStyle(style)
    }

    fun setIncomingBubbleStyle(style: IncomingBubbleStyle) {
        hapticManager.tapLight()
        preferencesManager.setIncomingBubbleStyle(style)
    }

    fun setSoundsEnabled(enabled: Boolean) {
        hapticManager.tapLight()
        preferencesManager.setSoundsEnabled(enabled)
        syncNotificationChannelAsync()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        preferencesManager.setHapticsEnabled(enabled)
        if (enabled) hapticManager.tapSend()
    }

    fun setReceiveChime(chime: ReceiveChime) {
        hapticManager.tapLight()
        preferencesManager.setReceiveChime(chime)
        syncNotificationChannelAsync()
        soundManager.playReceiveSound(overrideChime = chime)
    }

    fun setCustomSendSound(uri: String?) {
        preferencesManager.setCustomSendSoundUri(uri)
        if (uri != null) soundManager.playSendSound()
    }

    fun setCustomReceiveSound(uri: String?) {
        preferencesManager.setCustomReceiveSoundUri(uri)
        syncNotificationChannelAsync()
        if (uri != null) soundManager.playReceiveSound()
    }

    fun setDeliveryReportsEnabled(enabled: Boolean) {
        hapticManager.tapLight()
        preferencesManager.setDeliveryReportsEnabled(enabled)
    }

    fun setSendReactionsAsSms(enabled: Boolean) {
        hapticManager.tapLight()
        preferencesManager.setSendReactionsAsSms(enabled)
    }

    fun setIncludeReplyQuoteSms(enabled: Boolean) {
        hapticManager.tapLight()
        preferencesManager.setIncludeReplyQuoteSms(enabled)
    }

    fun loadMoreMessages() {
        if (_hasOlderMessages.value) {
            _messagePageLimit.value = (_messagePageLimit.value + MESSAGE_PAGE_STEP).coerceAtMost(FULL_HISTORY_LIMIT)
        }
    }

    fun loadAllMessagesForSearch() {
        if (_messagePageLimit.value < FULL_HISTORY_LIMIT && _hasOlderMessages.value) {
            _messagePageLimit.value = FULL_HISTORY_LIMIT
        }
    }

    fun scheduleMessage(
        context: android.content.Context,
        threadId: Long,
        address: String,
        displayName: String,
        body: String,
        subId: Int,
        scheduledAtMillis: Long,
    ) {
        val clean = body.trim()
        if (clean.isEmpty() || address.isBlank()) return
        hapticManager.tapSend()
        viewModelScope.launch(Dispatchers.IO) {
            val entity = ScheduledMessageEntity(
                threadId = threadId,
                address = address,
                displayName = displayName,
                body = clean,
                subId = subId,
                scheduledAtMillis = scheduledAtMillis,
            )
            val id = metaDao.insertScheduled(entity)
            SmsScheduler.schedule(context, entity.copy(id = id))
            smsRepo.saveDraft(threadId, address, "")
        }
    }

    fun cancelScheduledMessage(context: android.content.Context, id: Long) {
        hapticManager.tapLight()
        viewModelScope.launch(Dispatchers.IO) {
            SmsScheduler.cancel(context, id)
            metaDao.deleteScheduled(id)
        }
    }

    fun sendScheduledNow(context: android.content.Context, item: ScheduledMessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            SmsScheduler.cancel(context, item.id)
            metaDao.deleteScheduled(item.id)
            sendMessage(
                address = item.address,
                body = item.body,
                threadId = item.threadId,
                subId = item.subId,
            )
        }
    }

    fun setLiteBlurEnabled(enabled: Boolean) {
        hapticManager.tapLight()
        preferencesManager.setLiteBlurEnabled(enabled)
    }

    fun resetCustomSounds() {
        hapticManager.tapLight()
        preferencesManager.resetCustomSounds()
        syncNotificationChannelAsync()
        soundManager.playReceiveSound()
    }

    private fun syncNotificationChannelAsync() {
        val currentPrefs = preferences.value
        viewModelScope.launch(Dispatchers.IO) {
            SmsNotificationHelper.ensureChannel(container.appContext, currentPrefs)
        }
    }

    companion object {
        private const val FAST_OPEN_PAGE_SIZE = 32
        private const val INITIAL_MESSAGE_PAGE_SIZE = 90
        private const val MESSAGE_PAGE_STEP = 100
        private const val FULL_HISTORY_LIMIT = 50_000
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MessagesViewModel(container) as T
        }
    }
}
