package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.AppPreferences
import com.example.data.BubbleStyle
import com.example.data.ReceiveChime
import com.example.data.local.MessageMetaEntity
import com.example.data.local.ThreadMetaEntity
import com.example.sms.ContactInfo
import com.example.sms.ConversationItem
import com.example.sms.SendEffect
import com.example.sms.SimCardInfo
import com.example.sms.SmsMessageItem
import com.example.sms.SmsNotificationHelper
import com.example.sms.SmsRepository
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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

    private val _activeSims = MutableStateFlow(smsRepo.getActiveSims())
    val activeSims: StateFlow<List<SimCardInfo>> = _activeSims.asStateFlow()

    private val _defaultSmsSubId = MutableStateFlow(smsRepo.getDefaultSmsSubId())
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

    private val smsSignal = combine(
        smsRepo.observeSmsChanges(),
        _refreshTick,
        _hasSmsPermissions,
    ) { ts, tick, _ -> ts + tick }

    private val rawConversations: StateFlow<List<SmsRepository.RawConversation>> = combine(
        smsSignal,
        _hasContactsPermission,
        preferences,
    ) { _, _, prefs ->
        val unknown = if (prefs.language == AppLanguage.PERSIAN) "ناشناس" else "Unknown"
        val loaded = smsRepo.loadRawConversations(unknown)
        _isConversationsLoaded.value = true
        loaded
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
            )
        }.sortedWith(
            compareByDescending<ConversationItem> { it.isPinned }
                .thenByDescending { if (it.isPinned) it.pinOrder else 0L }
                .thenByDescending { it.timestamp }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val activeRawMessages: StateFlow<List<SmsRepository.RawSmsMessage>> = combine(
        _activeThreadId,
        smsSignal,
    ) { threadId, _ ->
        if (threadId == null || threadId <= 0L) {
            _isMessagesLoaded.value = true
            emptyList()
        } else {
            val list = smsRepo.loadMessagesForThread(threadId)
            _isMessagesLoaded.value = true
            list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val activeMetaMessages: StateFlow<List<MessageMetaEntity>> = _activeThreadId
        .flatMapLatest { threadId ->
            if (threadId == null || threadId <= 0L) flowOf(emptyList())
            else metaDao.observeMessageMetaForThread(threadId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeMessages: StateFlow<List<SmsMessageItem>> = combine(
        activeRawMessages,
        activeMetaMessages,
    ) { rawList, metaList ->
        val metaMap = metaList.associateBy { it.messageId }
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
        com.example.sms.SmsSmartFormat.processThreadMessages(mapped)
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
        if (_activeThreadId.value != threadId) {
            _isMessagesLoaded.value = false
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
        viewModelScope.launch {
            smsRepo.markThreadRead(threadId, true)
            SmsNotificationHelper.cancelNotification(context, threadId)
            _refreshTick.value += 1
        }
    }

    fun openFilters() {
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
        _screenStack.value = _screenStack.value + AppScreen.NewMessage
        searchContacts("")
        hapticManager.tapLight()
    }

    fun openSettings() {
        _screenStack.value = _screenStack.value + AppScreen.Settings
        hapticManager.tapLight()
    }

    fun openContactInfo(threadId: Long, address: String) {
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
        val isSenderIdOnly = address.any { it.isLetter() }
        viewModelScope.launch {
            smsRepo.setMessageReaction(messageId, threadId, emoji)
            if (isAdding && prefs.sendReactionsAsSms && address.isNotBlank() && targetBody.isNotBlank() && !isSenderIdOnly) {
                val reactionText = com.example.sms.SmsSmartFormat.formatReactionSms(
                    emoji = emoji,
                    targetBody = targetBody,
                    isPersian = prefs.language == AppLanguage.PERSIAN,
                )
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

    fun setSoundsEnabled(enabled: Boolean) {
        hapticManager.tapLight()
        preferencesManager.setSoundsEnabled(enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        preferencesManager.setHapticsEnabled(enabled)
        if (enabled) hapticManager.tapSend()
    }

    fun setReceiveChime(chime: ReceiveChime) {
        hapticManager.tapLight()
        preferencesManager.setReceiveChime(chime)
        soundManager.playReceiveSound(overrideChime = chime)
    }

    fun setCustomSendSound(uri: String?) {
        preferencesManager.setCustomSendSoundUri(uri)
        if (uri != null) soundManager.playSendSound()
    }

    fun setCustomReceiveSound(uri: String?) {
        preferencesManager.setCustomReceiveSoundUri(uri)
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

    fun resetCustomSounds() {
        hapticManager.tapLight()
        preferencesManager.resetCustomSounds()
        soundManager.playReceiveSound()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MessagesViewModel(container) as T
        }
    }
}
