package com.example

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import com.example.sms.SmsNotificationHelper
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ContactInfoScreen
import com.example.ui.screens.ConversationsScreen
import com.example.ui.screens.FiltersScreen
import com.example.ui.screens.NewMessageScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalIosColors
import com.example.ui.theme.TOMessagesTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MessagesViewModel

class MainActivity : ComponentActivity() {
    private var vmRef: MessagesViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        volumeControlStream = AudioManager.STREAM_NOTIFICATION

        val app = application as TOMessagesApp
        val factory = MessagesViewModel.Factory(app.container)

        setContent {
            val vm: MessagesViewModel = viewModel(factory = factory)
            vmRef = vm

            val context = LocalContext.current
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val screenStack by vm.screenStack.collectAsStateWithLifecycle()
            val screen = screenStack.lastOrNull() ?: AppScreen.Conversations
            val previousScreen = if (screenStack.size >= 2) screenStack[screenStack.lastIndex - 1] else null
            val conversations by vm.conversations.collectAsStateWithLifecycle()
            val activeMessages by vm.activeMessages.collectAsStateWithLifecycle()
            val activeThreadMeta by vm.activeThreadMeta.collectAsStateWithLifecycle()
            val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
            val filter by vm.filter.collectAsStateWithLifecycle()
            val hasSmsPerms by vm.hasSmsPermissions.collectAsStateWithLifecycle()
            val hasContactsPerm by vm.hasContactsPermission.collectAsStateWithLifecycle()
            val isDefaultSms by vm.isDefaultSmsApp.collectAsStateWithLifecycle()
            val activeSims by vm.activeSims.collectAsStateWithLifecycle()
            val defaultSmsSubId by vm.defaultSmsSubId.collectAsStateWithLifecycle()
            val contactResults by vm.contactSearchResults.collectAsStateWithLifecycle()
            val activeEffect by vm.activeEffect.collectAsStateWithLifecycle()
            val sendError by vm.sendError.collectAsStateWithLifecycle()
            val isConversationsLoaded by vm.isConversationsLoaded.collectAsStateWithLifecycle()
            val isMessagesLoaded by vm.isMessagesLoaded.collectAsStateWithLifecycle()
            val messageSearchResults by vm.messageSearchResults.collectAsStateWithLifecycle()
            val hasOlderMessages by vm.hasOlderMessages.collectAsStateWithLifecycle()
            val activeScheduledMessages by vm.activeScheduledMessages.collectAsStateWithLifecycle()

            val permissionsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                vm.refreshPermissionsAndRole()
            }

            val roleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                vm.refreshPermissionsAndRole()
            }

            val requestAllPermissions = {
                val list = mutableListOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.READ_CONTACTS,
                    Manifest.permission.READ_PHONE_STATE,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    list.add(Manifest.permission.POST_NOTIFICATIONS)
                }
                permissionsLauncher.launch(list.toTypedArray())
            }

            val requestDefaultSmsRole = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val rm = getSystemService(RoleManager::class.java)
                        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_SMS) && !rm.isRoleHeld(RoleManager.ROLE_SMS)) {
                            roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_SMS))
                        }
                    } else {
                        val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                            putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
                        }
                        roleLauncher.launch(intent)
                    }
                } catch (_: Exception) {
                }
            }

            LaunchedEffect(Unit) {
                handleIncomingIntent(intent, vm)
            }

            LaunchedEffect(sendError) {
                sendError?.let {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    vm.clearSendError()
                }
            }

            TOMessagesTheme(
                themeMode = prefs.themeMode,
                language = prefs.language,
            ) {
                val iosColors = LocalIosColors.current
                val iosSlideEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
                var prevStackSize by remember { mutableIntStateOf(screenStack.size) }
                val isForward = screenStack.size >= prevStackSize
                LaunchedEffect(screenStack.size) { prevStackSize = screenStack.size }

                val scope = rememberCoroutineScope()
                val density = LocalDensity.current
                val dragOffsetPx = remember { Animatable(0f) }
                var isDraggingBack by remember { mutableStateOf(false) }
                var skipNextTransition by remember { mutableStateOf(false) }
                var latestWidthPx by remember { mutableFloatStateOf(1f) }
                var lastVelocitySign by remember { mutableFloatStateOf(0f) }
                var inboxScrollIndex by rememberSaveable { mutableIntStateOf(0) }
                var inboxScrollOffset by rememberSaveable { mutableIntStateOf(0) }

                LaunchedEffect(screenStack) {
                    dragOffsetPx.snapTo(0f)
                    isDraggingBack = false
                    if (skipNextTransition) {
                        kotlinx.coroutines.delay(16)
                        skipNextTransition = false
                    }
                }

                val handleSwipeBackDrag: (Float) -> Unit = { delta ->
                    if (!isDraggingBack) {
                        isDraggingBack = true
                        lastVelocitySign = 0f
                    }
                    lastVelocitySign = lastVelocitySign * 0.5f + delta * 0.5f
                    val next = (dragOffsetPx.value + delta).coerceIn(0f, latestWidthPx)
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        dragOffsetPx.snapTo(next)
                    }
                }

                val handleSwipeBackEnd: () -> Unit = {
                    val shouldPop = dragOffsetPx.value > latestWidthPx * 0.25f || lastVelocitySign > 7f
                    scope.launch {
                        if (shouldPop) {
                            dragOffsetPx.animateTo(latestWidthPx, tween(190, easing = iosSlideEasing))
                            // Atomic state swap prevents the 1-frame jump where the new screen renders off-screen
                            Snapshot.withMutableSnapshot {
                                skipNextTransition = true
                                isDraggingBack = false
                                vm.navigateBack()
                            }
                            dragOffsetPx.snapTo(0f)
                        } else {
                            dragOffsetPx.animateTo(0f, spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMedium))
                            isDraggingBack = false
                        }
                    }
                }

                val handleSwipeBackCancel: () -> Unit = {
                    scope.launch {
                        dragOffsetPx.animateTo(0f, spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMedium))
                        isDraggingBack = false
                    }
                }

                val renderScreen: @Composable (AppScreen) -> Unit = { target ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(iosColors.background),
                    ) {
                    when (target) {
                        is AppScreen.Conversations -> {
                            ConversationsScreen(
                                conversations = conversations,
                                isLoaded = isConversationsLoaded,
                                searchQuery = searchQuery,
                                filter = filter,
                                hasSmsPermissions = hasSmsPerms,
                                isDefaultSmsApp = isDefaultSms,
                                onSearchChange = vm::setSearchQuery,
                                onFilterChange = vm::setFilter,
                                onOpenFilters = vm::openFilters,
                                onConversationClick = { item ->
                                    vm.openConversation(item.threadId, item.address, item.displayName, context)
                                },
                                onNewMessage = vm::openNewMessage,
                                onOpenSettings = vm::openSettings,
                                onRequestPermissions = requestAllPermissions,
                                onRequestDefaultSms = requestDefaultSmsRole,
                                onTogglePin = { vm.togglePin(it.threadId, it.address) },
                                onToggleMute = { vm.toggleMute(it.threadId, it.address) },
                                onDeleteThread = { vm.deleteThread(it.threadId) },
                                onDeleteMultiple = vm::deleteThreads,
                                onMarkRead = vm::markThreadRead,
                                messageSearchResults = messageSearchResults,
                                onMessageResultClick = { hit ->
                                    vm.openConversationAtMessage(
                                        threadId = hit.threadId,
                                        address = hit.address,
                                        initialName = hit.displayName,
                                        messageId = hit.messageId,
                                        highlightQuery = searchQuery.trim(),
                                        context = context,
                                    )
                                },
                                initialScrollIndex = inboxScrollIndex,
                                initialScrollOffset = inboxScrollOffset,
                                onScrollPositionChanged = { idx, off ->
                                    if (screen is AppScreen.Conversations) {
                                        inboxScrollIndex = idx
                                        inboxScrollOffset = off
                                    }
                                },
                            )
                        }

                        is AppScreen.Filters -> {
                            FiltersScreen(
                                conversations = conversations,
                                onSelectFilter = vm::selectFilterFromHub,
                                onOpenSettings = vm::openSettings,
                                onBack = vm::navigateBack,
                            )
                        }

                        is AppScreen.Chat -> {
                            val convo = conversations.firstOrNull { it.threadId == target.threadId }
                            ChatScreen(
                                threadId = target.threadId,
                                address = target.address,
                                displayName = convo?.displayName ?: target.initialName ?: target.address,
                                photoUri = convo?.photoUri,
                                colorIndex = convo?.colorIndex ?: kotlin.math.abs(target.address.hashCode()),
                                messages = activeMessages,
                                isLoaded = isMessagesLoaded,
                                initialDraft = activeThreadMeta?.draftText ?: convo?.draftText.orEmpty(),
                                globalBubbleStyle = prefs.bubbleStyle,
                                threadBubbleOverride = activeThreadMeta?.bubbleStyleOverride ?: convo?.bubbleStyleOverride,
                                globalIncomingBubbleStyle = prefs.incomingBubbleStyle,
                                threadIncomingBubbleOverride = activeThreadMeta?.incomingBubbleStyleOverride ?: convo?.incomingBubbleStyleOverride,
                                activeSims = activeSims,
                                defaultSmsSubId = defaultSmsSubId,
                                preferredSubId = activeThreadMeta?.preferredSubId ?: convo?.preferredSubId ?: -1,
                                chatBackgroundKey = activeThreadMeta?.chatBackgroundKey ?: convo?.chatBackgroundKey ?: prefs.defaultChatBackgroundKey,
                                activeEffect = activeEffect,
                                initialHighlightMessageId = target.initialHighlightMessageId,
                                initialSearchQuery = target.initialSearchQuery,
                                liteBlurEnabled = prefs.liteBlurEnabled,
                                hasOlderMessages = hasOlderMessages,
                                scheduledMessages = activeScheduledMessages,
                                onClearEffect = vm::clearActiveEffect,
                                onBack = vm::navigateBack,
                                onOpenContactInfo = {
                                    vm.openContactInfo(target.threadId, target.address)
                                },
                                onSendMessage = { body, subId, replyTo, effect ->
                                    vm.sendMessage(
                                        address = target.address,
                                        body = body,
                                        threadId = target.threadId,
                                        subId = subId,
                                        replyToMessageId = replyTo?.id,
                                        replyToPreview = replyTo?.body,
                                        effect = effect,
                                    )
                                },
                                onSaveDraft = { draft -> vm.saveDraft(target.threadId, target.address, draft) },
                                onSelectSim = { subId -> vm.setPreferredSim(target.threadId, target.address, subId) },
                                onReactMessage = { msg, emoji, subId ->
                                    vm.toggleReaction(
                                        messageId = msg.id,
                                        threadId = target.threadId,
                                        emoji = emoji,
                                        targetBody = msg.body,
                                        address = target.address,
                                        subId = subId,
                                        currentReaction = msg.reactionEmoji,
                                    )
                                },
                                onDeleteMessage = { msg -> vm.deleteMessage(msg.id) },
                                onLoadMoreMessages = vm::loadMoreMessages,
                                onLoadAllMessagesForSearch = vm::loadAllMessagesForSearch,
                                onScheduleMessage = { body, subId, scheduledAtMillis ->
                                    vm.scheduleMessage(
                                        context = context,
                                        threadId = target.threadId,
                                        address = target.address,
                                        displayName = convo?.displayName ?: target.initialName ?: target.address,
                                        body = body,
                                        subId = subId,
                                        scheduledAtMillis = scheduledAtMillis,
                                    )
                                },
                                onCancelScheduledMessage = { id -> vm.cancelScheduledMessage(context, id) },
                                onSendScheduledNow = { item -> vm.sendScheduledNow(context, item) },
                                onSwipeBackDrag = handleSwipeBackDrag,
                                onSwipeBackEnd = handleSwipeBackEnd,
                                onSwipeBackCancel = handleSwipeBackCancel,
                            )
                        }

                        is AppScreen.NewMessage -> {
                            NewMessageScreen(
                                contacts = contactResults,
                                hasContactsPermission = hasContactsPerm,
                                onQueryChange = vm::searchContacts,
                                onSelectRecipient = { addr, name ->
                                    vm.openConversationByAddress(addr, name, context)
                                },
                                onBack = vm::navigateBack,
                            )
                        }

                        is AppScreen.ContactInfoView -> {
                            val convo = conversations.firstOrNull { it.threadId == target.threadId }
                            ContactInfoScreen(
                                displayName = convo?.displayName ?: target.address,
                                address = target.address,
                                photoUri = convo?.photoUri,
                                colorIndex = convo?.colorIndex ?: kotlin.math.abs(target.address.hashCode()),
                                isPinned = convo?.isPinned ?: false,
                                isMuted = convo?.isMuted ?: false,
                                globalBubbleStyle = prefs.bubbleStyle,
                                bubbleStyleOverride = activeThreadMeta?.bubbleStyleOverride ?: convo?.bubbleStyleOverride,
                                globalIncomingBubbleStyle = prefs.incomingBubbleStyle,
                                incomingBubbleStyleOverride = activeThreadMeta?.incomingBubbleStyleOverride ?: convo?.incomingBubbleStyleOverride,
                                hasCustomAvatar = convo?.hasCustomAvatar ?: false,
                                hasCustomName = convo?.hasCustomName ?: false,
                                chatBackgroundKey = activeThreadMeta?.chatBackgroundKey ?: convo?.chatBackgroundKey ?: prefs.defaultChatBackgroundKey,
                                onBack = vm::navigateBack,
                                onTogglePin = { vm.togglePin(target.threadId, target.address) },
                                onToggleMute = { vm.toggleMute(target.threadId, target.address) },
                                onSetBubbleOverride = { style ->
                                    vm.setThreadBubbleOverride(target.threadId, target.address, style)
                                },
                                onSetIncomingBubbleOverride = { style ->
                                    vm.setThreadIncomingBubbleOverride(target.threadId, target.address, style)
                                },
                                onSetCustomAvatar = { uri ->
                                    vm.setThreadCustomAvatar(target.threadId, target.address, uri)
                                },
                                onSetCustomName = { name ->
                                    vm.setThreadCustomName(target.threadId, target.address, name)
                                },
                                onSetChatBackground = { key ->
                                    vm.setThreadChatBackground(target.threadId, target.address, key)
                                },
                                onDeleteThread = { vm.deleteThread(target.threadId, returnHome = true) },
                            )
                        }

                        is AppScreen.Settings -> {
                            SettingsScreen(
                                preferences = prefs,
                                isDefaultSmsApp = isDefaultSms,
                                onRequestDefaultSms = requestDefaultSmsRole,
                                onLanguageChange = vm::setLanguage,
                                onThemeModeChange = vm::setThemeMode,
                                onBubbleStyleChange = vm::setBubbleStyle,
                                onIncomingBubbleStyleChange = vm::setIncomingBubbleStyle,
                                onSoundsEnabledChange = vm::setSoundsEnabled,
                                onHapticsEnabledChange = vm::setHapticsEnabled,
                                onReceiveChimeChange = vm::setReceiveChime,
                                onCustomSendSoundPicked = vm::setCustomSendSound,
                                onCustomReceiveSoundPicked = vm::setCustomReceiveSound,
                                onPreviewSendSound = { vm.soundManager.playSendSound() },
                                onPreviewReceiveSound = { vm.soundManager.playReceiveSound() },
                                onResetCustomSounds = vm::resetCustomSounds,
                                onDeliveryReportsChange = vm::setDeliveryReportsEnabled,
                                onSendReactionsAsSmsChange = vm::setSendReactionsAsSms,
                                onIncludeReplyQuoteSmsChange = vm::setIncludeReplyQuoteSms,
                                onLiteBlurChange = vm::setLiteBlurEnabled,
                                onDefaultChatBackgroundChange = vm::setDefaultChatBackground,
                                onBack = vm::navigateBack,
                            )
                        }
                    }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(iosColors.background),
                ) {
                    val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                    latestWidthPx = widthPx
                    val swipeProgress = (dragOffsetPx.value / widthPx).coerceIn(0f, 1f)
                    val isRtl = prefs.language.isRtl
                    val canEdgeSwipeBack = previousScreen != null &&
                        screen !is AppScreen.NewMessage &&
                        screen !is AppScreen.Chat

                    // Under-layer screen visible during interactive swipe-back with subtle parallax & scrim
                    if (previousScreen != null && isDraggingBack && swipeProgress > 0.001f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(iosColors.background)
                                .graphicsLayer {
                                    val shift = widthPx * 0.25f * (1f - swipeProgress)
                                    translationX = if (isRtl) shift else -shift
                                },
                        ) {
                            renderScreen(previousScreen)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.18f * (1f - swipeProgress))),
                            )
                        }
                    }

                    // Active foreground screen with solid opaque Telegram/iOS push/pop + interactive swipe-back everywhere
                    val swipeModifier = if (previousScreen != null && screen !is AppScreen.Chat) {
                        Modifier.pointerInput(screen, isRtl, widthPx) {
                            var isBackDrag = false
                            detectHorizontalDragGestures(
                                onDragStart = { isBackDrag = false },
                                onDragEnd = {
                                    if (isBackDrag) handleSwipeBackEnd()
                                    isBackDrag = false
                                },
                                onDragCancel = {
                                    if (isBackDrag) handleSwipeBackCancel()
                                    isBackDrag = false
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    val backDelta = if (isRtl) -dragAmount else dragAmount
                                    if (!isBackDrag && kotlin.math.abs(dragAmount) > 2f && backDelta > 0f) {
                                        isBackDrag = true
                                    }
                                    if (isBackDrag) {
                                        change.consume()
                                        handleSwipeBackDrag(backDelta)
                                    }
                                },
                            )
                        }
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(swipeModifier)
                            .graphicsLayer {
                                if (isDraggingBack) {
                                    translationX = if (isRtl) -dragOffsetPx.value else dragOffsetPx.value
                                }
                            },
                    ) {
                        AnimatedContent(
                            targetState = screen,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(iosColors.background),
                            transitionSpec = {
                                if (skipNextTransition) {
                                    (androidx.compose.animation.EnterTransition.None togetherWith
                                        androidx.compose.animation.ExitTransition.None).apply {
                                        targetContentZIndex = 1f
                                    }
                                } else if (targetState is AppScreen.NewMessage) {
                                    (slideInVertically(tween(290, easing = iosSlideEasing)) { it } togetherWith
                                        slideOutVertically(tween(290, easing = iosSlideEasing)) { 0 }).apply {
                                        targetContentZIndex = 1f
                                    }
                                } else if (initialState is AppScreen.NewMessage) {
                                    (slideInVertically(tween(250, easing = iosSlideEasing)) { 0 } togetherWith
                                        slideOutVertically(tween(250, easing = iosSlideEasing)) { it }).apply {
                                        targetContentZIndex = -1f
                                    }
                                } else if (isForward) {
                                    val sign = if (isRtl) -1 else 1
                                    (slideInHorizontally(tween(290, easing = iosSlideEasing)) { sign * it } togetherWith
                                        slideOutHorizontally(tween(290, easing = iosSlideEasing)) { -sign * (it / 4) }).apply {
                                        targetContentZIndex = 1f
                                    }
                                } else {
                                    val sign = if (isRtl) -1 else 1
                                    (slideInHorizontally(tween(260, easing = iosSlideEasing)) { -sign * (it / 4) } togetherWith
                                        slideOutHorizontally(tween(260, easing = iosSlideEasing)) { sign * it }).apply {
                                        targetContentZIndex = -1f
                                    }
                                }
                            },
                            label = "ios_screen_transition",
                        ) { target ->
                            renderScreen(target)
                        }

                        // Soft trailing edge shadow during drag-back
                        if (isDraggingBack && swipeProgress > 0.001f) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxHeight()
                                    .width(20.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            if (isRtl) {
                                                listOf(Color.Black.copy(alpha = 0.16f * (1f - swipeProgress)), Color.Transparent)
                                            } else {
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f * (1f - swipeProgress)))
                                            }
                                        )
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.sms.ActiveChatTracker.isAppInForeground = true
        vmRef?.refreshPermissionsAndRole()
    }

    override fun onPause() {
        super.onPause()
        com.example.sms.ActiveChatTracker.isAppInForeground = false
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        vmRef?.let { handleIncomingIntent(intent, it) }
    }

    private fun handleIncomingIntent(intent: Intent?, vm: MessagesViewModel) {
        if (intent == null) return
        val threadId = intent.getLongExtra(SmsNotificationHelper.EXTRA_THREAD_ID, -1L)
        val extraAddr = intent.getStringExtra(SmsNotificationHelper.EXTRA_ADDRESS)
        if (threadId >= 0L && !extraAddr.isNullOrBlank()) {
            vm.openConversation(threadId, extraAddr, context = this)
            return
        }
        val scheme = intent.data?.scheme?.lowercase()
        if (scheme == "sms" || scheme == "smsto" || scheme == "mms" || scheme == "mmsto") {
            val rawPart = intent.data?.schemeSpecificPart.orEmpty()
            val number = rawPart.substringBefore("?").trim()
            val prefillBody = intent.getStringExtra("sms_body")
                ?: intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: rawPart.substringAfter("body=", "").takeIf { it.isNotBlank() }?.let { android.net.Uri.decode(it) }
            if (number.isNotBlank()) {
                if (!prefillBody.isNullOrBlank()) {
                    val existing = vm.conversations.value.firstOrNull { it.address == number }
                    if (existing != null) vm.saveDraft(existing.threadId, number, prefillBody)
                }
                vm.openConversationByAddress(number, context = this)
            }
        }
    }
}
