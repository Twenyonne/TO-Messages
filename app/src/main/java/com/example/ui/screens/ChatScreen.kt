package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.data.BubbleStyle
import com.example.data.IncomingBubbleStyle
import com.example.data.local.ScheduledMessageEntity
import com.example.sms.AllReactionEmojis
import com.example.sms.MessageDeliveryStatus
import com.example.sms.SendEffect
import com.example.sms.SimCardInfo
import com.example.sms.SmsMessageItem
import com.example.sms.SmsSmartFormat
import java.util.Calendar
import java.util.Locale
import com.example.sms.TapbackEmojis
import com.example.ui.components.ChatWallpaper
import com.example.ui.components.ChatWallpaperBackground
import com.example.ui.components.IosAvatar
import com.example.ui.components.IosBubbleShape
import com.example.ui.components.IosInsetDivider
import com.example.ui.components.ReactionEffectOverlay
import com.example.ui.components.TapbackBadge
import com.example.ui.components.formatChatHeaderDate
import com.example.ui.components.formatShortTime
import com.example.ui.components.resolveIncomingColors
import com.example.ui.components.resolveOutgoingAccent
import com.example.ui.components.resolveOutgoingBrush
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    threadId: Long,
    address: String,
    displayName: String,
    photoUri: String?,
    colorIndex: Int,
    messages: List<SmsMessageItem>,
    isLoaded: Boolean,
    initialDraft: String,
    globalBubbleStyle: BubbleStyle,
    threadBubbleOverride: String?,
    globalIncomingBubbleStyle: IncomingBubbleStyle = IncomingBubbleStyle.DEFAULT,
    threadIncomingBubbleOverride: String? = null,
    activeSims: List<SimCardInfo>,
    defaultSmsSubId: Int,
    preferredSubId: Int,
    chatBackgroundKey: String? = null,
    initialHighlightMessageId: Long? = null,
    initialSearchQuery: String? = null,
    liteBlurEnabled: Boolean = false,
    hasOlderMessages: Boolean = false,
    scheduledMessages: List<ScheduledMessageEntity> = emptyList(),
    activeEffect: SendEffect?,
    onClearEffect: () -> Unit,
    onBack: () -> Unit,
    onOpenContactInfo: () -> Unit,
    onSendMessage: (body: String, subId: Int, replyTo: SmsMessageItem?, effect: SendEffect) -> Unit,
    onSaveDraft: (String) -> Unit,
    onSelectSim: (Int) -> Unit,
    onReactMessage: (SmsMessageItem, String, Int) -> Unit,
    onDeleteMessage: (SmsMessageItem) -> Unit,
    onLoadMoreMessages: () -> Unit = {},
    onLoadAllMessagesForSearch: () -> Unit = {},
    onScheduleMessage: (body: String, subId: Int, scheduledAtMillis: Long) -> Unit = { _, _, _ -> },
    onCancelScheduledMessage: (Long) -> Unit = {},
    onSendScheduledNow: (ScheduledMessageEntity) -> Unit = {},
    onSwipeBackDrag: (Float) -> Unit = {},
    onSwipeBackEnd: () -> Unit = {},
    onSwipeBackCancel: () -> Unit = {},
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    var draft by remember(threadId) { mutableStateOf(initialDraft) }
    var replyingTo by remember { mutableStateOf<SmsMessageItem?>(null) }
    var selectedMessageForTapback by remember { mutableStateOf<SmsMessageItem?>(null) }
    var failedMessageForSheet by remember { mutableStateOf<SmsMessageItem?>(null) }
    var showTechnicalErrorDetails by remember { mutableStateOf(false) }
    var showPlusSheet by remember { mutableStateOf(false) }
    var showEffectSheet by remember { mutableStateOf(false) }
    var showScheduleSheet by remember { mutableStateOf(false) }
    var showLocationOffDialog by remember { mutableStateOf(false) }
    var waitingForLocationEnable by remember { mutableStateOf(false) }
    val draftFocusRequester = remember { FocusRequester() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Jump-to-message & zoom/glow highlight animation state (used by reply jumps & reactions)
    var pulseTargetId by remember(threadId) { mutableStateOf<Long?>(null) }
    var pulseNonce by remember(threadId) { mutableIntStateOf(0) }
    var pendingReplyJump by remember(threadId) { mutableStateOf<Triple<Long?, String?, Int>?>(null) }
    var prevReactionsById by remember(threadId) { mutableStateOf<Map<Long, String?>>(emptyMap()) }
    var hasSeededReactions by remember(threadId) { mutableStateOf(false) }
    var prevOldestId by remember(threadId) { mutableStateOf<Long?>(null) }
    var prevMsgCount by remember(threadId) { mutableIntStateOf(0) }
    var reactionEffectEmoji by remember(threadId) { mutableStateOf<String?>(null) }
    var reactionEffectNonce by remember(threadId) { mutableIntStateOf(0) }
    var reactionEffectOrigin by remember(threadId) { mutableStateOf<Offset?>(null) }
    var rootTopLeftInRoot by remember(threadId) { mutableStateOf(Offset.Zero) }
    val bubbleCenters = remember(threadId) { HashMap<Long, Offset>() }
    var lastLocalReactionKey by remember(threadId) { mutableStateOf<Pair<Long, String>?>(null) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { contactUri ->
        if (contactUri != null) {
            val formatted = readContactCardFromUri(context, contactUri)
            if (!formatted.isNullOrBlank()) {
                draft = if (draft.isBlank()) formatted else "$draft\n$formatted"
                onSaveDraft(draft)
            }
        }
    }

    val fetchAndInsertLocation: () -> Unit = {
        fetchBestLocationLink(context) { link ->
            if (link != null) {
                draft = if (draft.isBlank()) link else "$draft\n$link"
                onSaveDraft(draft)
            } else {
                Toast.makeText(context, strings.locationUnavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val startLocationFlowWithPermission: () -> Unit = {
        if (isLocationProviderEnabled(context)) {
            fetchAndInsertLocation()
        } else {
            showLocationOffDialog = true
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            startLocationFlowWithPermission()
        } else {
            Toast.makeText(context, strings.locationPermissionNeeded, Toast.LENGTH_SHORT).show()
        }
    }

    // Automatically continue fetching location once the user turns it on in Settings and returns
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && waitingForLocationEnable) {
                waitingForLocationEnable = false
                if (isLocationProviderEnabled(context)) {
                    fetchAndInsertLocation()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Only pulse/scroll/burst when a live reaction arrives or changes on an already-seeded chat (never on open or pagination)
    LaunchedEffect(isLoaded, messages) {
        if (!isLoaded) return@LaunchedEffect
        val currentMap = messages.associate { it.id to it.reactionEmoji }
        val currentOldestId = messages.firstOrNull()?.id
        if (!hasSeededReactions) {
            if (messages.isEmpty()) {
                delay(180)
                if (!hasSeededReactions) {
                    prevReactionsById = emptyMap()
                    prevOldestId = null
                    prevMsgCount = 0
                    hasSeededReactions = true
                }
                return@LaunchedEffect
            }
            prevReactionsById = currentMap
            prevOldestId = currentOldestId
            prevMsgCount = messages.size
            hasSeededReactions = true
            return@LaunchedEffect
        }
        // Re-seed silently when Stage-2 hydration or pagination prepends older history
        val didPrependOlderHistory = prevMsgCount > 0 &&
            messages.size > prevMsgCount &&
            (currentOldestId != prevOldestId || (messages.size - prevMsgCount) >= 4)
        if (didPrependOlderHistory) {
            prevReactionsById = currentMap
            prevOldestId = currentOldestId
            prevMsgCount = messages.size
            return@LaunchedEffect
        }
        val changedEntry = currentMap.entries.firstOrNull { (id, emoji) ->
            emoji != null &&
                id in prevReactionsById &&
                prevReactionsById[id] != emoji
        }
        prevReactionsById = currentMap
        prevOldestId = currentOldestId
        prevMsgCount = messages.size
        if (changedEntry != null) {
            val targetIdx = messages.indexOfFirst { it.id == changedEntry.key }
            if (targetIdx >= 0) {
                val revIdx = (messages.lastIndex - targetIdx).coerceAtLeast(0)
                val isCurrentlyVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == revIdx }
                pulseTargetId = changedEntry.key
                pulseNonce += 1
                val reactedPair = changedEntry.key to (changedEntry.value ?: "")
                val isLocalEcho = lastLocalReactionKey == reactedPair
                if (isLocalEcho) {
                    lastLocalReactionKey = null
                }
                if (!isCurrentlyVisible) {
                    listState.animateScrollToItem(revIdx)
                    delay(48)
                }
                if (!isLocalEcho) {
                    reactionEffectOrigin = bubbleCenters[changedEntry.key]
                    reactionEffectEmoji = changedEntry.value
                    reactionEffectNonce += 1
                }
            }
        }
    }

    // Complete a pending reply jump once older messages finish loading
    LaunchedEffect(messages.size, pendingReplyJump) {
        val req = pendingReplyJump ?: return@LaunchedEffect
        val targetIdx = SmsSmartFormat.findReplyTargetIndex(
            messages = messages,
            replyToMessageId = req.first,
            replyToPreview = req.second,
            beforeIndex = req.third.coerceAtMost(messages.size),
        )
        if (targetIdx >= 0) {
            val targetId = messages[targetIdx].id
            val revIdx = (messages.lastIndex - targetIdx).coerceAtLeast(0)
            pendingReplyJump = null
            pulseTargetId = targetId
            pulseNonce += 1
            listState.animateScrollToItem(revIdx)
        } else if (!hasOlderMessages) {
            pendingReplyJump = null
        }
    }

    // Telegram-style in-chat search state
    var isSearchActive by remember(threadId, initialSearchQuery) {
        mutableStateOf(!initialSearchQuery.isNullOrBlank())
    }
    var chatSearchQuery by remember(threadId, initialSearchQuery) {
        mutableStateOf(initialSearchQuery.orEmpty())
    }
    val searchFocusRequester = remember { FocusRequester() }
    var hasAppliedInitialHighlight by remember(threadId, initialHighlightMessageId) {
        mutableStateOf(false)
    }

    val searchMatchIndices = remember(messages, chatSearchQuery, isSearchActive) {
        if (!isSearchActive || chatSearchQuery.isBlank()) {
            emptyList()
        } else {
            val normQuery = normalizeSearchText(chatSearchQuery)
            if (normQuery.isEmpty()) {
                emptyList()
            } else {
                messages.mapIndexedNotNull { index, msg ->
                    if (normalizeSearchText(msg.body).contains(normQuery)) index else null
                }
            }
        }
    }

    var activeMatchPos by remember(threadId, chatSearchQuery) {
        mutableStateOf(-1)
    }

    // Keep activeMatchPos valid and honor initialHighlightMessageId once loaded
    LaunchedEffect(isLoaded, isSearchActive, chatSearchQuery, searchMatchIndices, initialHighlightMessageId) {
        if (!isSearchActive || searchMatchIndices.isEmpty()) {
            activeMatchPos = -1
            return@LaunchedEffect
        }
        if (!hasAppliedInitialHighlight && initialHighlightMessageId != null) {
            val hitPos = searchMatchIndices.indexOfFirst { messages.getOrNull(it)?.id == initialHighlightMessageId }
            if (hitPos >= 0) {
                activeMatchPos = hitPos
                hasAppliedInitialHighlight = true
                return@LaunchedEffect
            }
        }
        if (activeMatchPos !in searchMatchIndices.indices) {
            activeMatchPos = searchMatchIndices.lastIndex
        }
    }

    // Auto-scroll to active search hit smoothly (accounting for reverseLayout index order)
    LaunchedEffect(isLoaded, isSearchActive, searchMatchIndices, activeMatchPos, messages.size) {
        if (isLoaded && isSearchActive && activeMatchPos in searchMatchIndices.indices) {
            val targetOrigIdx = searchMatchIndices[activeMatchPos]
            if (targetOrigIdx in messages.indices) {
                val revIdx = (messages.lastIndex - targetOrigIdx).coerceAtLeast(0)
                listState.animateScrollToItem(revIdx)
            }
        }
    }

    // Ensure full thread history loads when activating in-chat search
    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            onLoadAllMessagesForSearch()
            if (initialHighlightMessageId == null) {
                delay(80)
                try {
                    searchFocusRequester.requestFocus()
                } catch (_: Exception) {
                }
            }
        }
    }

    // Automatically paginate older messages when scrolling up near the oldest loaded item
    val shouldLoadMore by remember(messages.size, hasOlderMessages) {
        derivedStateOf {
            if (!hasOlderMessages || messages.isEmpty()) false
            else {
                val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisible >= (messages.size - 10).coerceAtLeast(0)
            }
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onLoadMoreMessages()
    }

    BackHandler {
        when {
            selectedMessageForTapback != null -> selectedMessageForTapback = null
            failedMessageForSheet != null -> failedMessageForSheet = null
            showScheduleSheet -> showScheduleSheet = false
            showEffectSheet -> showEffectSheet = false
            showPlusSheet -> showPlusSheet = false
            isSearchActive -> {
                isSearchActive = false
                chatSearchQuery = ""
            }
            else -> {
                onSaveDraft(draft)
                onBack()
            }
        }
    }
    val latestIncomingSubId = remember(messages, activeSims) {
        messages.lastOrNull { msg ->
            !msg.isOutgoing && msg.subId >= 0 && activeSims.any { it.subscriptionId == msg.subId }
        }?.subId ?: -1
    }
    var selectedSubId by remember(preferredSubId, latestIncomingSubId, defaultSmsSubId, activeSims) {
        mutableStateOf(
            when {
                preferredSubId >= 0 && activeSims.any { it.subscriptionId == preferredSubId } -> preferredSubId
                latestIncomingSubId >= 0 -> latestIncomingSubId
                defaultSmsSubId >= 0 && activeSims.any { it.subscriptionId == defaultSmsSubId } -> defaultSmsSubId
                else -> activeSims.firstOrNull()?.subscriptionId ?: -1
            }
        )
    }

    // Swipe-to-reveal timestamp (+ SIM card name on dual-SIM) offset
    val timestampRevealPx = remember { Animatable(0f) }
    val hasDualSim = activeSims.size >= 2
    val maxRevealPx = with(density) { (if (hasDualSim) 78.dp else 58.dp).toPx() }
    val currentMaxRevealPx by rememberUpdatedState(maxRevealPx)

    val effectiveBubbleStyle = remember(threadBubbleOverride, globalBubbleStyle) {
        BubbleStyle.fromKey(threadBubbleOverride ?: globalBubbleStyle.key)
    }
    val effectiveIncomingStyle = remember(threadIncomingBubbleOverride, globalIncomingBubbleStyle) {
        IncomingBubbleStyle.fromKey(threadIncomingBubbleOverride ?: globalIncomingBubbleStyle.key)
    }
    // Mobile carriers cannot receive SMS replies to alphabetic sender IDs like "My_irancel".
    val isSenderIdOnly = remember(address) {
        address.any { it.isLetter() }
    }

    val outgoingBrush = remember(effectiveBubbleStyle, colors) {
        resolveOutgoingBrush(effectiveBubbleStyle, colors)
    }
    val sendAccent = remember(effectiveBubbleStyle, colors) {
        resolveOutgoingAccent(effectiveBubbleStyle, colors)
    }
    val (incomingBubbleBg, incomingBubbleText) = remember(effectiveIncomingStyle, colors) {
        resolveIncomingColors(effectiveIncomingStyle, colors)
    }

    // With reverseLayout = true the list opens directly at index 0 (newest message) with zero jump!
    // Only glide down when a brand-new message arrives while not searching or paginating older ones.
    var lastNewestMessageId by remember(threadId) { mutableStateOf<Long?>(null) }
    LaunchedEffect(threadId, messages.lastOrNull()?.id) {
        val newestId = messages.lastOrNull()?.id
        if (
            newestId != null &&
            lastNewestMessageId != null &&
            newestId != lastNewestMessageId &&
            !isSearchActive &&
            listState.firstVisibleItemIndex <= 4
        ) {
            listState.animateScrollToItem(0)
        }
        lastNewestMessageId = newestId
    }

    // Clear effect animation after playback
    LaunchedEffect(activeEffect) {
        if (activeEffect != null) {
            delay(1800)
            onClearEffect()
        }
    }

    val lastOutgoingId = remember(messages) { messages.lastOrNull { it.isOutgoing }?.id }
    val slamShake = remember { Animatable(0f) }
    LaunchedEffect(activeEffect) {
        if (activeEffect == SendEffect.SLAM) {
            for (offset in listOf(14f, -12f, 9f, -6f, 3f, 0f)) {
                slamShake.animateTo(offset, tween(45))
            }
        }
    }

    val activeWallpaper = remember(chatBackgroundKey) { ChatWallpaper.fromKey(chatBackgroundKey) }
    val hazeState = rememberHazeState()
    val glassBarStyle = remember(colors.isDark) {
        if (colors.isDark) {
            HazeStyle(
                backgroundColor = Color(0xFF141416),
                tint = HazeTint(Color(0xFF141416).copy(alpha = 0.44f)),
                blurRadius = 24.dp,
                noiseFactor = 0.05f,
                fallbackTint = HazeTint(Color(0xFF141416).copy(alpha = 0.80f)),
            )
        } else {
            HazeStyle(
                backgroundColor = Color.White,
                tint = HazeTint(Color.White.copy(alpha = 0.44f)),
                blurRadius = 24.dp,
                noiseFactor = 0.05f,
                fallbackTint = HazeTint(Color.White.copy(alpha = 0.80f)),
            )
        }
    }
    val liteGlassBg = remember(colors.isDark) {
        if (colors.isDark) Color(0xFF161618).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.88f)
    }
    val reversedMessages = remember(messages) { messages.asReversed() }
    var topBarHeightDp by remember { mutableStateOf(96.dp) }
    var bottomBarHeightDp by remember { mutableStateOf(64.dp) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .onGloballyPositioned { rootTopLeftInRoot = it.positionInRoot() }
            .offset { IntOffset(slamShake.value.roundToInt(), 0) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .let { if (selectedMessageForTapback != null) it.blur(12.dp) else it }
                .imePadding(),
        ) {
            // Full-bleed wallpaper & scrolling messages source layer passing beneath glass header & composer
            val currentOnSwipeBackDrag by androidx.compose.runtime.rememberUpdatedState(onSwipeBackDrag)
            val currentOnSwipeBackEnd by androidx.compose.runtime.rememberUpdatedState(onSwipeBackEnd)
            val currentOnSwipeBackCancel by androidx.compose.runtime.rememberUpdatedState(onSwipeBackCancel)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .pointerInput(layoutDirection) {
                        var activeMode = 0 // 0 = undecided, 1 = timestamp reveal, 2 = swipe back
                        detectHorizontalDragGestures(
                            onDragStart = { activeMode = 0 },
                            onDragEnd = {
                                if (activeMode == 2) {
                                    currentOnSwipeBackEnd()
                                } else {
                                    scope.launch {
                                        timestampRevealPx.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                }
                                activeMode = 0
                            },
                            onDragCancel = {
                                if (activeMode == 2) {
                                    currentOnSwipeBackCancel()
                                } else {
                                    scope.launch {
                                        timestampRevealPx.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                }
                                activeMode = 0
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                // Positive backDelta means dragging in the "go back" direction (left→right in LTR, right→left in RTL)
                                val backDelta = if (layoutDirection == LayoutDirection.Rtl) -dragAmount else dragAmount
                                if (activeMode == 0 && kotlin.math.abs(dragAmount) > 2f) {
                                    activeMode = if (backDelta > 0f) 2 else 1
                                }
                                when (activeMode) {
                                    2 -> {
                                        change.consume()
                                        currentOnSwipeBackDrag(backDelta)
                                    }
                                    1 -> {
                                        val revealDelta = -backDelta
                                        val next = (timestampRevealPx.value + revealDelta).coerceIn(0f, currentMaxRevealPx)
                                        scope.launch { timestampRevealPx.snapTo(next) }
                                    }
                                }
                            },
                        )
                    },
            ) {
                ChatWallpaperBackground(wallpaperKey = chatBackgroundKey)
                if (!isLoaded && messages.isEmpty()) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = colors.secondaryLabel,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(26.dp),
                    )
                } else if (messages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        IosAvatar(
                            name = displayName,
                            photoUri = photoUri,
                            colorIndex = colorIndex,
                            size = 76.dp,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(displayName, style = MaterialTheme.typography.titleMedium, color = colors.label)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.startConversation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryLabel,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        reverseLayout = true,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = topBarHeightDp + 10.dp,
                            bottom = bottomBarHeightDp + 10.dp,
                        ),
                    ) {
                        itemsIndexed(
                            items = reversedMessages,
                            key = { idx, msg -> if (msg.id > 0L) "id_${msg.id}" else "tmp_${idx}_${msg.timestamp}" },
                        ) { revIndex, msg ->
                            val origIndex = messages.lastIndex - revIndex
                            val prev = messages.getOrNull(origIndex - 1)
                            val next = messages.getOrNull(origIndex + 1)

                            val showDateSeparator = prev == null || (msg.timestamp - prev.timestamp) > 45 * 60_000L
                            val isLastInGroup = next == null ||
                                next.isOutgoing != msg.isOutgoing ||
                                (next.timestamp - msg.timestamp) > 5 * 60_000L
                            val isFirstInGroup = prev == null ||
                                prev.isOutgoing != msg.isOutgoing ||
                                showDateSeparator ||
                                (msg.timestamp - prev.timestamp) > 5 * 60_000L

                            Column {
                                if (showDateSeparator) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = if (origIndex == 0) 2.dp else 14.dp, bottom = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        val dateContent: @Composable () -> Unit = {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = if (activeWallpaper.hasTint) {
                                                    Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                } else Modifier,
                                            ) {
                                                if (origIndex == 0 && !hasOlderMessages) {
                                                    Text(
                                                        text = strings.textMessageHeader,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = colors.secondaryLabel.copy(alpha = 0.9f),
                                                    )
                                                    Spacer(Modifier.height(1.dp))
                                                }
                                                Text(
                                                    text = formatChatHeaderDate(msg.timestamp, strings),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                    color = colors.secondaryLabel,
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                        }
                                        if (activeWallpaper.hasTint) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = colors.cardBackground.copy(alpha = if (colors.isDark) 0.55f else 0.72f),
                                            ) { dateContent() }
                                        } else {
                                            dateContent()
                                        }
                                    }
                                } else if (isFirstInGroup) {
                                    Spacer(Modifier.height(8.dp))
                                } else {
                                    Spacer(Modifier.height(2.dp))
                                }

                                MessageBubbleRow(
                                    message = msg,
                                    showTail = isLastInGroup,
                                    outgoingBrush = outgoingBrush,
                                    incomingBubbleBg = incomingBubbleBg,
                                    incomingBubbleText = incomingBubbleText,
                                    revealFraction = (timestampRevealPx.value / maxRevealPx).coerceIn(0f, 1f),
                                    isLastOutgoing = msg.id == lastOutgoingId,
                                    activeSims = activeSims,
                                    highlightQuery = if (isSearchActive) chatSearchQuery else "",
                                    isActiveSearchMatch = isSearchActive && searchMatchIndices.getOrNull(activeMatchPos) == origIndex,
                                    highlightPulseNonce = if (msg.id == pulseTargetId) pulseNonce else 0,
                                    onReplyQuoteClick = if (!msg.replyToPreview.isNullOrBlank()) {
                                        {
                                            val targetIdx = SmsSmartFormat.findReplyTargetIndex(
                                                messages = messages,
                                                replyToMessageId = msg.replyToMessageId,
                                                replyToPreview = msg.replyToPreview,
                                                beforeIndex = origIndex,
                                            )
                                            if (targetIdx >= 0) {
                                                val targetId = messages[targetIdx].id
                                                val revIdx = (messages.lastIndex - targetIdx).coerceAtLeast(0)
                                                pulseTargetId = targetId
                                                pulseNonce += 1
                                                scope.launch { listState.animateScrollToItem(revIdx) }
                                            } else if (hasOlderMessages) {
                                                pendingReplyJump = Triple(msg.replyToMessageId, msg.replyToPreview, origIndex)
                                                onLoadAllMessagesForSearch()
                                            }
                                        }
                                    } else null,
                                    onLongPress = { selectedMessageForTapback = msg },
                                    onReplySwipe = { replyingTo = msg },
                                    onFailedTap = {
                                        showTechnicalErrorDetails = false
                                        failedMessageForSheet = msg
                                    },
                                    onPositionedCenter = { centerInRoot ->
                                        bubbleCenters[msg.id] = centerInRoot - rootTopLeftInRoot
                                    },
                                )
                            }
                        }
                        if (hasOlderMessages) {
                            item(key = "load_older_messages") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.cardBackground.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { onLoadMoreMessages() }
                                            .testTag("load_older_messages_button"),
                                    ) {
                                        Text(
                                            text = strings.loadOlderMessages,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.accentBlue,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Interactive sleek right-edge scrollbar (appears smoothly while scrolling or dragging)
                    if (reversedMessages.size > 8) {
                        ChatGlassScrollbar(
                            listState = listState,
                            accentColor = sendAccent,
                            getMessageTimestamp = { revIdx -> reversedMessages.getOrNull(revIdx)?.timestamp },
                            modifier = Modifier
                                .align(AbsoluteAlignment.TopRight)
                                .padding(
                                    top = topBarHeightDp + 10.dp,
                                    bottom = bottomBarHeightDp + 10.dp,
                                    end = 4.dp,
                                ),
                        )
                    }
                }
            }

            // Smooth animated floating "Jump to Latest" button when scrolled upward
            val showScrollToBottom by remember(isSearchActive) {
                derivedStateOf {
                    !isSearchActive && listState.firstVisibleItemIndex >= 3
                }
            }
            AnimatedVisibility(
                visible = showScrollToBottom,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.78f, animationSpec = spring(dampingRatio = 0.75f)),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.82f),
                modifier = Modifier
                    .align(AbsoluteAlignment.BottomRight)
                    .padding(end = 16.dp, bottom = bottomBarHeightDp + 12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (colors.isDark) Color(0xFF28282E).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.94f),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(
                            width = 0.75.dp,
                            color = if (colors.isDark) Color.White.copy(alpha = 0.18f) else colors.separator.copy(alpha = 0.40f),
                            shape = CircleShape,
                        )
                        .clickable {
                            scope.launch {
                                if (listState.firstVisibleItemIndex > 18) {
                                    listState.scrollToItem(14)
                                }
                                listState.animateScrollToItem(0)
                            }
                        }
                        .testTag("scroll_to_bottom_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Scroll to latest",
                            tint = sendAccent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            // Floating frosted-glass iOS Chat Header (uses lightweight translucent glass when Lite Glass Mode is ON)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        topBarHeightDp = with(density) { size.height.toDp() }
                    }
                    .let {
                        if (liteBlurEnabled) it.background(liteGlassBg)
                        else it.hazeEffect(state = hazeState, style = glassBarStyle)
                    }
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                if (isSearchActive) {
                    val searchPillFill = if (colors.isDark) Color(0xFF28282C).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.80f)
                    val searchPillBorder = if (colors.isDark) Color.White.copy(alpha = 0.22f) else colors.separator.copy(alpha = 0.42f)
                    val searchHasRtl = remember(chatSearchQuery) { containsRtlScript(chatSearchQuery) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .padding(start = 10.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(19.dp))
                                .border(0.85.dp, searchPillBorder, RoundedCornerShape(19.dp))
                                .background(searchPillFill)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = strings.searchInChat,
                                tint = colors.secondaryLabel,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (chatSearchQuery.isEmpty()) {
                                    Text(
                                        text = strings.searchInChat,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                                        color = colors.secondaryLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    value = chatSearchQuery,
                                    onValueChange = { chatSearchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 15.sp,
                                        color = colors.label,
                                        textDirection = if (searchHasRtl) TextDirection.Rtl else TextDirection.Ltr,
                                    ),
                                    cursorBrush = SolidColor(colors.accentBlue),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            if (searchMatchIndices.isNotEmpty()) {
                                                activeMatchPos = if (activeMatchPos > 0) activeMatchPos - 1 else searchMatchIndices.lastIndex
                                            }
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(searchFocusRequester)
                                        .testTag("chat_search_input"),
                                )
                            }
                            if (chatSearchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(colors.secondaryLabel.copy(alpha = 0.25f))
                                        .clickable { chatSearchQuery = "" }
                                        .testTag("chat_search_clear_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.cancel,
                                        tint = colors.label,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        androidx.compose.material3.TextButton(
                            onClick = {
                                isSearchActive = false
                                chatSearchQuery = ""
                            },
                            modifier = Modifier.testTag("chat_search_cancel_button"),
                        ) {
                            Text(
                                text = strings.cancel,
                                color = colors.accentBlue,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(horizontal = 4.dp),
                    ) {
                        IconButton(
                            onClick = {
                                onSaveDraft(draft)
                                onBack()
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .testTag("chat_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                                contentDescription = "Back",
                                tint = colors.accentBlue,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        // Centered Avatar + Name -> opens ContactInfo (balanced cleanly regardless of trailing buttons)
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 96.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenContactInfo() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("chat_header_info_button"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            IosAvatar(
                                name = displayName,
                                photoUri = photoUri,
                                colorIndex = colorIndex,
                                size = 34.dp,
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = colors.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.secondaryLabel,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { isSearchActive = true },
                                modifier = Modifier.testTag("chat_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = strings.searchInChat,
                                    tint = colors.accentBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$address"))
                                    try {
                                        context.startActivity(dialIntent)
                                    } catch (_: Exception) {
                                    }
                                },
                                modifier = Modifier.testTag("chat_call_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = strings.call,
                                    tint = colors.accentBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
                // Subtle luminous bottom glass rim matching the composer bar
                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.78f),
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (colors.isDark) Color.Black.copy(alpha = 0.22f) else colors.separator.copy(alpha = 0.30f),
                )
            }

            // Floating frosted-glass Bottom Sheet (scheduled strip + reply bar + SIM pills + slim composer)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        bottomBarHeightDp = with(density) { size.height.toDp() }
                    }
                    .let {
                        if (liteBlurEnabled) it.background(liteGlassBg)
                        else it.hazeEffect(state = hazeState, style = glassBarStyle)
                    },
            ) {
                // Luminous subtle top glass highlight line
                HorizontalDivider(
                    thickness = 0.65.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.84f),
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (colors.isDark) Color.Black.copy(alpha = 0.22f) else colors.separator.copy(alpha = 0.22f),
                )

                // Pending scheduled SMS banner strip
                AnimatedVisibility(visible = !isSearchActive && scheduledMessages.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        scheduledMessages.take(2).forEach { sched ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(sendAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f))
                                    .border(
                                        width = 0.7.dp,
                                        color = sendAccent.copy(alpha = 0.32f),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = strings.scheduledLabel,
                                    tint = sendAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${strings.scheduledLabel} · ${formatShortDateTime(sched.scheduledAtMillis)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = sendAccent,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = sched.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = { onSendScheduledNow(sched) },
                                    modifier = Modifier.testTag("scheduled_send_now_${sched.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Send,
                                        contentDescription = strings.sendNow,
                                        tint = sendAccent,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onCancelScheduledMessage(sched.id) },
                                    modifier = Modifier.testTag("scheduled_cancel_${sched.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.cancel,
                                        tint = colors.secondaryLabel,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (isSearchActive) {
                    // Telegram-style frosted glass search match navigator bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(52.dp)
                            .padding(start = 16.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val counterText = when {
                            chatSearchQuery.isBlank() -> strings.searchInChat
                            searchMatchIndices.isEmpty() -> strings.noMatches
                            else -> "${activeMatchPos + 1} / ${searchMatchIndices.size}"
                        }
                        Text(
                            text = counterText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = if (searchMatchIndices.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (searchMatchIndices.isNotEmpty()) colors.label else colors.secondaryLabel,
                            modifier = Modifier.weight(1f),
                        )
                        val hasHits = searchMatchIndices.isNotEmpty()
                        IconButton(
                            enabled = hasHits,
                            onClick = {
                                activeMatchPos = if (activeMatchPos > 0) activeMatchPos - 1 else searchMatchIndices.lastIndex
                            },
                            modifier = Modifier.testTag("chat_search_prev_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Previous match",
                                tint = if (hasHits) colors.accentBlue else colors.tertiaryLabel,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        IconButton(
                            enabled = hasHits,
                            onClick = {
                                activeMatchPos = if (activeMatchPos < searchMatchIndices.lastIndex) activeMatchPos + 1 else 0
                            },
                            modifier = Modifier.testTag("chat_search_next_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Next match",
                                tint = if (hasHits) colors.accentBlue else colors.tertiaryLabel,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                } else {
                // Inline Reply Preview Bar
                AnimatedVisibility(visible = replyingTo != null) {
                    replyingTo?.let { target ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(32.dp)
                                    .clip(CircleShape)
                                    .background(sendAccent),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.replyingTo} ${if (target.isOutgoing) strings.sent else displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = sendAccent,
                                )
                                Text(
                                    text = target.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.secondaryLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = { replyingTo = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = colors.secondaryLabel, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Warn cleanly if this sender is an alphanumeric service ID (cannot receive replies)
                if (isSenderIdOnly) {
                    Surface(
                        color = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
                                "این سرشماره یک‌طرفه است ($address) و اپراتور اجازه ارسال پاسخ به آن را نمی‌دهد."
                            } else {
                                "Replies cannot be sent to service sender ID \"$address\"."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryLabel,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }

                // Dual-SIM Selector Pill (shown only on multi-SIM phones)
                if (activeSims.size >= 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        activeSims.forEach { sim ->
                            val isSelected = selectedSubId == sim.subscriptionId
                            val cleanSimLabel = remember(sim, strings.simPrefix) {
                                sim.preferredDisplayLabel(strings.simPrefix)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> sendAccent.copy(alpha = if (colors.isDark) 0.24f else 0.16f)
                                            colors.isDark -> Color.White.copy(alpha = 0.09f)
                                            else -> Color.White.copy(alpha = 0.50f)
                                        }
                                    )
                                    .border(
                                        width = 0.75.dp,
                                        color = when {
                                            isSelected -> sendAccent.copy(alpha = 0.35f)
                                            colors.isDark -> Color.White.copy(alpha = 0.16f)
                                            else -> colors.separator.copy(alpha = 0.30f)
                                        },
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        selectedSubId = sim.subscriptionId
                                        onSelectSim(sim.subscriptionId)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SimCard,
                                    contentDescription = null,
                                    tint = if (isSelected) sendAccent else colors.secondaryLabel,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = cleanSimLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) sendAccent else colors.secondaryLabel,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Slim authentic frosted-glass iOS Composer Bar (~38dp single-line pill)
                val isSingleLineDraft = draft.length < 28 && !draft.contains('\n')
                val pillFill = if (colors.isDark) Color(0xFF28282C).copy(alpha = 0.76f) else Color.White.copy(alpha = 0.78f)
                val pillBorderBrush = remember(colors.isDark, colors.separator) {
                    if (colors.isDark) {
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.10f))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.96f), colors.separator.copy(alpha = 0.45f))
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = if (isSingleLineDraft) Alignment.CenterVertically else Alignment.Bottom,
                ) {
                    // Circular frosted '+' Attachment / Quick Reply button
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (colors.isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.56f))
                            .border(
                                width = 0.75.dp,
                                color = if (colors.isDark) Color.White.copy(alpha = 0.20f) else colors.separator.copy(alpha = 0.35f),
                                shape = CircleShape,
                            )
                            .clickable { showPlusSheet = true }
                            .testTag("composer_plus_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.quickReplies,
                            tint = colors.secondaryLabel,
                            modifier = Modifier.size(21.dp),
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    // Slightly more opaque frosted pill text input with thin luminous glass border
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .border(1.dp, pillBorderBrush, RoundedCornerShape(19.dp))
                            .background(pillFill)
                            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = if (isSingleLineDraft) Alignment.CenterVertically else Alignment.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = if (isSingleLineDraft) 2.dp else 4.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (draft.isEmpty()) {
                                Text(
                                    text = strings.textMessageHint,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                    ),
                                    color = colors.secondaryLabel,
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = draft,
                                onValueChange = {
                                    draft = it
                                    onSaveDraft(it)
                                },
                                maxLines = 5,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    color = colors.label,
                                ),
                                cursorBrush = SolidColor(sendAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(draftFocusRequester)
                                    .testTag("message_input"),
                            )
                        }

                        Spacer(Modifier.width(6.dp))

                        // Animated Blue/Green circular Up-Arrow Send button (long-press for effects!)
                        val hasText = draft.isNotBlank()
                        val btnScale = remember { Animatable(1f) }
                        LaunchedEffect(hasText) {
                            if (hasText) {
                                btnScale.animateTo(1.12f, tween(90))
                                btnScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                            }
                        }

                        Box(
                            modifier = Modifier
                                .scale(btnScale.value)
                                .size(29.dp)
                                .clip(CircleShape)
                                .background(if (hasText) sendAccent else sendAccent.copy(alpha = 0.25f))
                                .combinedClickable(
                                    enabled = hasText,
                                    onClick = {
                                        val textToSend = draft.trim()
                                        if (textToSend.isNotEmpty()) {
                                            onSendMessage(textToSend, selectedSubId, replyingTo, SendEffect.NORMAL)
                                            draft = ""
                                            replyingTo = null
                                        }
                                    },
                                    onLongClick = {
                                        if (hasText) showEffectSheet = true
                                    },
                                )
                                .testTag("send_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = strings.send,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
                }
            }
        }

        // Long-press Tapback + Context Menu Overlay with animated full-message expansion
        AnimatedVisibility(
            visible = selectedMessageForTapback != null,
            enter = fadeIn(tween(170)),
            exit = fadeOut(tween(130)),
        ) {
            val target = selectedMessageForTapback
            if (target != null) {
                var isExpanded by remember(target.id) { mutableStateOf(false) }
                var isOverflowing by remember(target.id) { mutableStateOf(false) }
                var isMoreExpanded by remember(target.id) { mutableStateOf(false) }
                var dragExpandFraction by remember(target.id) { mutableFloatStateOf(0f) }
                var isDraggingExpand by remember(target.id) { mutableStateOf(false) }
                val expandFraction by animateFloatAsState(
                    targetValue = if (isDraggingExpand) dragExpandFraction else if (isMoreExpanded) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "reaction_tray_expand",
                )
                val trayCornerDp by animateDpAsState(
                    targetValue = if (expandFraction > 0.14f) 22.dp else 28.dp,
                    animationSpec = spring(dampingRatio = 0.80f),
                    label = "reaction_tray_corner",
                )
                val dragThresholdPx = with(density) { 108.dp.toPx() }.coerceAtLeast(1f)
                val previewFormatted = remember(target.body) { buildFormattedBubbleText(target.body) }
                val previewScroll = rememberScrollState()
                val tailPadStart = if (!target.isOutgoing) 18.dp else 13.dp
                val tailPadEnd = if (target.isOutgoing) 18.dp else 13.dp

                val handleSelectReaction: (String) -> Unit = { emoji ->
                    val isRemoving = target.reactionEmoji == emoji
                    if (!isRemoving) {
                        lastLocalReactionKey = target.id to emoji
                        reactionEffectOrigin = bubbleCenters[target.id]
                        reactionEffectEmoji = emoji
                        reactionEffectNonce += 1
                    }
                    onReactMessage(target, emoji, selectedSubId)
                    selectedMessageForTapback = null
                    pulseTargetId = target.id
                    pulseNonce += 1
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.overlayDim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { selectedMessageForTapback = null },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .navigationBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 16.dp)
                            .widthIn(max = 388.dp),
                        horizontalAlignment = if (target.isOutgoing) Alignment.End else Alignment.Start,
                    ) {
                        // Unified Telegram-style Reaction Pill -> Morphing Emoji Grid (tap More OR drag toward More / down!)
                        val trayShape = RoundedCornerShape(trayCornerDp)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(14.dp, trayShape)
                                .animateEnterExit(enter = scaleIn(spring(dampingRatio = 0.65f))),
                            shape = trayShape,
                            color = colors.tapbackPillBg,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .pointerInput(target.id, layoutDirection) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    dragExpandFraction = expandFraction
                                                    isDraggingExpand = true
                                                },
                                                onDragEnd = {
                                                    isMoreExpanded = dragExpandFraction >= 0.30f
                                                    isDraggingExpand = false
                                                },
                                                onDragCancel = {
                                                    isMoreExpanded = dragExpandFraction >= 0.30f
                                                    isDraggingExpand = false
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    // Pulling toward More button (left in LTR, right in RTL) or downward opens; reverse collapses
                                                    val towardMoreX = if (layoutDirection == LayoutDirection.Rtl) dragAmount.x else -dragAmount.x
                                                    val combinedDelta = if (abs(dragAmount.y) >= abs(dragAmount.x)) {
                                                        dragAmount.y
                                                    } else {
                                                        towardMoreX
                                                    }
                                                    dragExpandFraction = (dragExpandFraction + combinedDelta / dragThresholdPx)
                                                        .coerceIn(0f, 1f)
                                                },
                                            )
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TapbackEmojis.forEach { emoji ->
                                        val isActive = target.reactionEmoji == emoji
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clickable { handleSelectReaction(emoji) }
                                                .testTag("tapback_$emoji"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isActive) sendAccent else Color.Transparent),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(text = emoji, fontSize = 21.sp)
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clickable { isMoreExpanded = !isMoreExpanded }
                                            .testTag("tapback_more_button"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isMoreExpanded || expandFraction > 0.3f) sendAccent
                                                    else if (colors.isDark) Color.White.copy(alpha = 0.12f)
                                                    else colors.searchFieldBg
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = strings.moreReactions,
                                                tint = if (isMoreExpanded || expandFraction > 0.3f) Color.White else colors.secondaryLabel,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .rotate(180f * expandFraction),
                                            )
                                        }
                                    }
                                }

                                if (expandFraction > 0.01f) {
                                    HorizontalDivider(
                                        color = colors.separator.copy(alpha = 0.25f * expandFraction),
                                        thickness = 0.5.dp,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = lerp(0.dp, 224.dp, expandFraction))
                                            .graphicsLayer {
                                                alpha = expandFraction.coerceIn(0f, 1f)
                                                val s = 0.90f + 0.10f * expandFraction
                                                scaleX = s
                                                scaleY = s
                                            },
                                    ) {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .verticalScroll(rememberScrollState())
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            AllReactionEmojis.forEach { emoji ->
                                                val isActive = target.reactionEmoji == emoji
                                                Box(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isActive) sendAccent else Color.Transparent)
                                                        .clickable { handleSelectReaction(emoji) }
                                                        .testTag("tapback_all_$emoji"),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(text = emoji, fontSize = 22.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Highlighted preview bubble — smoothly expands on tap or "Show Full Message"
                        Box(
                            modifier = Modifier
                                .clip(IosBubbleShape(target.isOutgoing, showTail = true))
                                .let {
                                    if (target.isOutgoing) it.background(outgoingBrush)
                                    else it.background(incomingBubbleBg)
                                }
                                .animateContentSize(
                                    animationSpec = spring(
                                        dampingRatio = 0.80f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    )
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    enabled = isOverflowing || isExpanded,
                                ) {
                                    isExpanded = !isExpanded
                                }
                                .heightIn(max = if (isExpanded) 380.dp else 140.dp)
                                .let { if (isExpanded) it.verticalScroll(previewScroll) else it }
                                .padding(start = tailPadStart, end = tailPadEnd, top = 10.dp, bottom = 10.dp),
                        ) {
                            Text(
                                text = previewFormatted,
                                color = if (target.isOutgoing) Color.White else incomingBubbleText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                ),
                                maxLines = if (isExpanded) Int.MAX_VALUE else 4,
                                overflow = TextOverflow.Ellipsis,
                                onTextLayout = { result ->
                                    if (!isExpanded && result.hasVisualOverflow) {
                                        isOverflowing = true
                                    }
                                },
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // iOS Context Action Menu
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.tapbackPillBg,
                            modifier = Modifier
                                .width(232.dp)
                                .shadow(12.dp, RoundedCornerShape(14.dp))
                                .animateEnterExit(
                                    enter = scaleIn(
                                        initialScale = 0.90f,
                                        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium),
                                    ) + fadeIn(tween(150))
                                ),
                        ) {
                            Column {
                                if (isOverflowing || isExpanded) {
                                    ContextMenuRow(
                                        label = if (isExpanded) strings.showLess else strings.showFullMessage,
                                        icon = if (isExpanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
                                        tint = colors.accentBlue,
                                        onClick = { isExpanded = !isExpanded },
                                    )
                                    IosInsetDivider(startPadding = 0.dp)
                                }
                                ContextMenuRow(
                                    label = strings.reply,
                                    icon = Icons.AutoMirrored.Rounded.Reply,
                                    tint = colors.label,
                                    onClick = {
                                        replyingTo = target
                                        selectedMessageForTapback = null
                                    },
                                )
                                IosInsetDivider(startPadding = 0.dp)
                                ContextMenuRow(
                                    label = strings.copy,
                                    icon = Icons.Rounded.ContentCopy,
                                    tint = colors.label,
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("SMS", target.body))
                                        Toast.makeText(context, strings.copied, Toast.LENGTH_SHORT).show()
                                        selectedMessageForTapback = null
                                    },
                                )
                                IosInsetDivider(startPadding = 0.dp)
                                ContextMenuRow(
                                    label = strings.delete,
                                    icon = Icons.Rounded.Delete,
                                    tint = colors.destructive,
                                    onClick = {
                                        onDeleteMessage(target)
                                        selectedMessageForTapback = null
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fullscreen Confetti / Hearts send effect overlay
        if (activeEffect == SendEffect.CONFETTI || activeEffect == SendEffect.HEARTS) {
            SendEffectOverlay(effect = activeEffect)
        }

        // Fullscreen Telegram-style emoji burst reaction animation originating from target bubble
        ReactionEffectOverlay(
            emoji = reactionEffectEmoji,
            nonce = reactionEffectNonce,
            origin = reactionEffectOrigin,
            liteMode = liteBlurEnabled,
        )
    }

    // Upgraded iOS-style '+' Attachment, Schedule & Quick Replies Sheet
    if (showPlusSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlusSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                // Primary SMS-reliable actions row (Contact, Location, Schedule)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PlusActionTile(
                        label = strings.attachmentContact,
                        icon = Icons.Rounded.Person,
                        bg = Color(0xFF007AFF),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plus_contact_tile"),
                        onClick = {
                            showPlusSheet = false
                            try {
                                contactPickerLauncher.launch(null)
                            } catch (_: Exception) {
                            }
                        },
                    )
                    PlusActionTile(
                        label = strings.attachmentLocation,
                        icon = Icons.Rounded.LocationOn,
                        bg = Color(0xFF34C759),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plus_location_tile"),
                        onClick = {
                            showPlusSheet = false
                            val hasFine = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                startLocationFlowWithPermission()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            }
                        },
                    )
                    PlusActionTile(
                        label = strings.attachmentSchedule,
                        icon = Icons.Rounded.Schedule,
                        bg = Color(0xFFFF9500),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plus_schedule_tile"),
                        onClick = {
                            showPlusSheet = false
                            if (draft.isBlank()) {
                                Toast.makeText(context, strings.scheduleEmptyDraftHint, Toast.LENGTH_SHORT).show()
                            } else {
                                showScheduleSheet = true
                            }
                        },
                    )
                }

                if (draft.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showPlusSheet = false
                                showEffectSheet = true
                            },
                        color = sendAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = sendAccent)
                            Spacer(Modifier.width(10.dp))
                            Text(strings.sendWithEffect, color = sendAccent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Text(
                    text = strings.quickReplies,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.secondaryLabel,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                strings.quickTemplates.forEach { tpl ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                draft = if (draft.isBlank()) tpl else "$draft $tpl"
                                onSaveDraft(draft)
                                showPlusSheet = false
                            },
                        color = colors.groupedBackground.takeIf { !colors.isDark } ?: colors.secondaryCard,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = tpl,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Schedule SMS Date/Time Picker Sheet
    if (showScheduleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showScheduleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = strings.scheduleSmsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.label,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                Text(
                    text = draft.trim(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryLabel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 14.dp),
                )
                val queueAt: (Long) -> Unit = { whenMillis ->
                    val textToQueue = draft.trim()
                    if (textToQueue.isNotEmpty()) {
                        onScheduleMessage(textToQueue, selectedSubId, whenMillis)
                        draft = ""
                        replyingTo = null
                    }
                    showScheduleSheet = false
                }
                ScheduleOptionRow(
                    label = strings.scheduleInOneHour,
                    onClick = { queueAt(System.currentTimeMillis() + 60 * 60_000L) },
                    testTag = "schedule_1h_option",
                )
                IosInsetDivider(startPadding = 44.dp)
                ScheduleOptionRow(
                    label = strings.scheduleTomorrowMorning,
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, 1)
                            set(Calendar.HOUR_OF_DAY, 9)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        queueAt(cal.timeInMillis)
                    },
                    testTag = "schedule_tomorrow_option",
                )
                IosInsetDivider(startPadding = 44.dp)
                ScheduleOptionRow(
                    label = strings.schedulePickDateTime,
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            add(Calendar.MINUTE, 30)
                        }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        val chosen = Calendar.getInstance().apply {
                                            set(year, month, day, hour, minute, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        val finalTime = chosen.timeInMillis.coerceAtLeast(System.currentTimeMillis() + 15_000L)
                                        queueAt(finalTime)
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    true,
                                ).show()
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).apply {
                            datePicker.minDate = System.currentTimeMillis() - 1000L
                        }.show()
                    },
                    testTag = "schedule_custom_option",
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Send With Effect Sheet
    if (showEffectSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEffectSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = strings.sendWithEffect,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.label,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                val effects = listOf(
                    SendEffect.NORMAL to strings.effectNormal,
                    SendEffect.SLAM to strings.effectSlam,
                    SendEffect.GENTLE to strings.effectGentle,
                    SendEffect.CONFETTI to strings.effectConfetti,
                    SendEffect.HEARTS to strings.effectHearts,
                )
                effects.forEach { (eff, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val textToSend = draft.trim()
                                if (textToSend.isNotEmpty()) {
                                    onSendMessage(textToSend, selectedSubId, replyingTo, eff)
                                    draft = ""
                                    replyingTo = null
                                }
                                showEffectSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = when (eff) {
                                SendEffect.NORMAL -> "💬"
                                SendEffect.SLAM -> "💥"
                                SendEffect.GENTLE -> "☁️"
                                SendEffect.CONFETTI -> "🎉"
                                SendEffect.HEARTS -> "❤️"
                            },
                            fontSize = 20.sp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = sendAccent, modifier = Modifier.size(18.dp))
                    }
                    if (eff != SendEffect.HEARTS) IosInsetDivider(startPadding = 44.dp)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Minimal iOS-style Failed Message Action Sheet
    val failedTarget = failedMessageForSheet
    if (failedTarget != null) {
        val rawResCode = if (failedTarget.errorCode == -1) -1 else (failedTarget.errorCode and 0xFF)
        val rawModemErr = if (failedTarget.errorCode > 0) (failedTarget.errorCode ushr 8) and 0xFFFF else 0
        val friendlyReason = when (rawResCode) {
            android.telephony.SmsManager.RESULT_ERROR_RADIO_OFF,
            android.telephony.SmsManager.RESULT_ERROR_NO_SERVICE -> strings.failedReasonNoService
            android.telephony.SmsManager.RESULT_ERROR_LIMIT_EXCEEDED -> strings.failedReasonLimit
            android.telephony.SmsManager.RESULT_ERROR_SHORT_CODE_NOT_ALLOWED,
            android.telephony.SmsManager.RESULT_ERROR_SHORT_CODE_NEVER_ALLOWED -> strings.failedReasonShortCode
            109 -> strings.failedReasonSmsc
            101, 106, 107, 108, 110, 111 -> strings.failedReasonCarrier
            else -> strings.failedReasonGeneric
        }
        val otherSim = activeSims.firstOrNull { it.subscriptionId != selectedSubId }

        ModalBottomSheet(
            onDismissRequest = { failedMessageForSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.destructive.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = colors.destructive,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.failed,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.label,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = friendlyReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryLabel,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )

                Spacer(Modifier.height(18.dp))

                // Try Again
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentBlue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val retryBody = failedTarget.body
                            val retryReply = failedTarget.replyToPreview
                            val retryId = failedTarget.replyToMessageId
                            onDeleteMessage(failedTarget)
                            failedMessageForSheet = null
                            onSendMessage(
                                retryBody,
                                selectedSubId,
                                if (!retryReply.isNullOrBlank()) failedTarget.copy(id = retryId ?: -1L, body = retryReply) else null,
                                SendEffect.NORMAL,
                            )
                        }
                        .testTag("failed_retry_button"),
                ) {
                    Text(
                        text = strings.tryAgain,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 13.dp),
                    )
                }

                // Edit & Resend
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.searchFieldBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val editBody = failedTarget.body
                            val editReplyPreview = failedTarget.replyToPreview
                            val editReplyId = failedTarget.replyToMessageId
                            draft = editBody
                            onSaveDraft(editBody)
                            if (!editReplyPreview.isNullOrBlank()) {
                                replyingTo = failedTarget.copy(id = editReplyId ?: -1L, body = editReplyPreview)
                            }
                            onDeleteMessage(failedTarget)
                            failedMessageForSheet = null
                            scope.launch {
                                delay(120)
                                try {
                                    draftFocusRequester.requestFocus()
                                } catch (_: Exception) {
                                }
                            }
                        }
                        .testTag("failed_edit_resend_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.accentBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.editAndResend,
                            color = colors.label,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        )
                    }
                }

                // Switch SIM option (dual-SIM phones only)
                if (otherSim != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.searchFieldBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val retryBody = failedTarget.body
                                selectedSubId = otherSim.subscriptionId
                                onSelectSim(otherSim.subscriptionId)
                                onDeleteMessage(failedTarget)
                                failedMessageForSheet = null
                                onSendMessage(retryBody, otherSim.subscriptionId, null, SendEffect.NORMAL)
                            }
                            .testTag("failed_switch_sim_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.SimCard, contentDescription = null, tint = colors.accentGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.sendWithOtherSim} ${otherSim.preferredDisplayLabel(strings.simPrefix)}",
                                color = colors.label,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Delete failed message
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.destructive.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onDeleteMessage(failedTarget)
                            failedMessageForSheet = null
                        }
                        .testTag("failed_delete_button"),
                ) {
                    Text(
                        text = strings.delete,
                        color = colors.destructive,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 13.dp),
                    )
                }

                // Subtle optional technical details toggle
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (showTechnicalErrorDetails) {
                        if (rawResCode == -1 || rawResCode == 255) {
                            "${strings.technicalDetails}: Unknown / -1"
                        } else if (rawModemErr > 0) {
                            "${strings.technicalDetails}: R=$rawResCode / M=$rawModemErr"
                        } else {
                            "${strings.technicalDetails}: $rawResCode"
                        }
                    } else {
                        strings.technicalDetails
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.tertiaryLabel,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showTechnicalErrorDetails = !showTechnicalErrorDetails }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showLocationOffDialog) {
        AlertDialog(
            onDismissRequest = { showLocationOffDialog = false },
            containerColor = colors.cardBackground,
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF34C759).copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF34C759),
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
            title = {
                Text(
                    text = strings.locationOffTitle,
                    color = colors.label,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Text(
                    text = strings.locationOffBody,
                    color = colors.secondaryLabel,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLocationOffDialog = false
                        waitingForLocationEnable = true
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) {
                            waitingForLocationEnable = false
                            Toast.makeText(context, strings.locationUnavailable, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("location_turn_on_button"),
                ) {
                    Text(strings.turnOnLocation, color = colors.accentBlue, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLocationOffDialog = false },
                    modifier = Modifier.testTag("location_cancel_button"),
                ) {
                    Text(strings.cancel, color = colors.secondaryLabel)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleRow(
    message: SmsMessageItem,
    showTail: Boolean,
    outgoingBrush: Brush,
    incomingBubbleBg: Color,
    incomingBubbleText: Color,
    revealFraction: Float,
    isLastOutgoing: Boolean,
    activeSims: List<SimCardInfo>,
    highlightQuery: String = "",
    isActiveSearchMatch: Boolean = false,
    highlightPulseNonce: Int = 0,
    onReplyQuoteClick: (() -> Unit)? = null,
    onLongPress: () -> Unit,
    onReplySwipe: () -> Unit,
    onFailedTap: () -> Unit,
    onPositionedCenter: ((Offset) -> Unit)? = null,
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val bubbleShape = remember(message.isOutgoing, showTail) {
        IosBubbleShape(isOutgoing = message.isOutgoing, showTail = showTail)
    }

    // Telegram-style zoom + animated RGB aura glow pulse when jumping to a reply or receiving a reaction
    val pulseScale = remember(message.id) { Animatable(1f) }
    val pulseGlow = remember(message.id) { Animatable(0f) }
    val pulseHue = remember(message.id) { Animatable(0f) }
    LaunchedEffect(highlightPulseNonce) {
        if (highlightPulseNonce > 0) {
            launch {
                pulseScale.snapTo(1f)
                pulseScale.animateTo(1.06f, tween(130))
                pulseScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
                )
            }
            launch {
                pulseHue.snapTo(0f)
                pulseHue.animateTo(360f, tween(960))
            }
            launch {
                pulseGlow.snapTo(0f)
                pulseGlow.animateTo(1f, tween(160))
                delay(260)
                pulseGlow.animateTo(0f, tween(520))
            }
        }
    }

    val slideWidth = if (activeSims.size >= 2) 68f else 48f
    val slideDp = ((if (layoutDirection == LayoutDirection.Rtl) slideWidth else -slideWidth) * revealFraction).dp
    // Match constant tailWidthDp reservation in IosBubbleShape so consecutive bubble text never shifts sideways
    val tailPadStart = if (!message.isOutgoing) 18.dp else 13.dp
    val tailPadEnd = if (message.isOutgoing) 18.dp else 13.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (message.reactionEmoji != null) 10.dp else 0.dp),
        horizontalAlignment = if (message.isOutgoing) Alignment.End else Alignment.Start,
    ) {
        // Inline Reply Quote Preview above bubble (tappable to jump to original message)
        if (!message.replyToPreview.isNullOrBlank()) {
            val quoteHasRtl = remember(message.replyToPreview) { containsRtlScript(message.replyToPreview) }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .let {
                        if (onReplyQuoteClick != null) it.clickable(onClick = onReplyQuoteClick) else it
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .widthIn(max = 220.dp)
                    .testTag("reply_quote_preview"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(if (onReplyQuoteClick != null) colors.accentBlue else colors.tertiaryLabel),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = cleanLineForDisplay(message.replyToPreview),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        textDirection = if (quoteHasRtl) TextDirection.Rtl else TextDirection.Ltr,
                        textAlign = if (quoteHasRtl) TextAlign.Right else TextAlign.Left,
                    ),
                    color = colors.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = if (message.isOutgoing) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            // Revealed timestamp (+ SIM card name on dual-SIM) tucked on the trailing edge
            if (revealFraction > 0.05f) {
                val messageSim = remember(message.subId, activeSims) {
                    if (activeSims.size >= 2 && message.subId >= 0) {
                        activeSims.firstOrNull { it.subscriptionId == message.subId }
                    } else null
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .widthIn(max = 64.dp)
                        .padding(end = 4.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = formatShortTime(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryLabel.copy(alpha = revealFraction),
                        maxLines = 1,
                    )
                    if (messageSim != null) {
                        val simAccent = if (messageSim.slotIndex == 0) colors.accentBlue else colors.accentGreen
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SimCard,
                                contentDescription = null,
                                tint = simAccent.copy(alpha = 0.85f * revealFraction),
                                modifier = Modifier.size(9.dp),
                            )
                            Text(
                                text = messageSim.preferredDisplayLabel(strings.simPrefix),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = colors.secondaryLabel.copy(alpha = 0.88f * revealFraction),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.offset(x = slideDp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (message.status == MessageDeliveryStatus.FAILED) {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.destructive)
                            .clickable(onClick = onFailedTap)
                            .testTag("failed_exclamation_badge"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "!",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 14.sp,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .widthIn(max = 274.dp)
                        .graphicsLayer {
                            scaleX = pulseScale.value
                            scaleY = pulseScale.value
                        },
                ) {
                    val contentAlpha = if (message.sendEffect == SendEffect.GENTLE) 0.92f else 1f
                    val cleanedLines = remember(message.body) {
                        message.body.split('\n').map(::cleanLineForDisplay)
                    }
                    val cleanedSingle = remember(cleanedLines) {
                        cleanedLines.joinToString("\n").trim()
                    }
                    val hasAnyRtl = remember(cleanedSingle) { containsRtlScript(cleanedSingle) }
                    val isEmojiOnly = remember(cleanedSingle) {
                        cleanedSingle.length <= 3 && cleanedSingle.any { it.code > 0x2000 }
                    }
                    val standaloneLocation = remember(cleanedSingle) {
                        parseStandaloneLocationLink(cleanedSingle)
                    }
                    val textColor = (if (message.isOutgoing) Color.White else incomingBubbleText).copy(alpha = contentAlpha)
                    val linkColor = if (message.isOutgoing) Color.White else colors.accentBlue
                    val rgbSpectrum = remember {
                        listOf(
                            Color(0xFFFF2D55),
                            Color(0xFFFF9500),
                            Color(0xFFFFCC00),
                            Color(0xFF34C759),
                            Color(0xFF00C7BE),
                            Color(0xFF007AFF),
                            Color(0xFFAF52DE),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .let {
                                if (onPositionedCenter != null) {
                                    it.onGloballyPositioned { coords ->
                                        val pos = coords.positionInRoot()
                                        onPositionedCenter(
                                            Offset(
                                                x = pos.x + coords.size.width / 2f,
                                                y = pos.y + coords.size.height / 2f,
                                            )
                                        )
                                    }
                                } else it
                            }
                            .clip(bubbleShape)
                            .let {
                                if (message.isOutgoing) it.background(outgoingBrush)
                                else it.background(incomingBubbleBg)
                            }
                            .let {
                                val glowStrength = pulseGlow.value
                                if (glowStrength > 0.01f) {
                                    val phase = (pulseHue.value / 360f) * rgbSpectrum.size
                                    val baseIdx = phase.toInt()
                                    val frac = phase - baseIdx
                                    val animatedBorderColors = List(rgbSpectrum.size + 1) { step ->
                                        val c0 = rgbSpectrum[(baseIdx + step) % rgbSpectrum.size]
                                        val c1 = rgbSpectrum[(baseIdx + step + 1) % rgbSpectrum.size]
                                        colorLerp(c0, c1, frac).copy(alpha = (0.90f * glowStrength).coerceIn(0f, 1f))
                                    }
                                    val rgbWashColors = List(rgbSpectrum.size + 1) { step ->
                                        val c0 = rgbSpectrum[(baseIdx + step) % rgbSpectrum.size]
                                        val c1 = rgbSpectrum[(baseIdx + step + 1) % rgbSpectrum.size]
                                        colorLerp(c0, c1, frac).copy(alpha = (0.24f * glowStrength).coerceIn(0f, 1f))
                                    }
                                    it.drawWithContent {
                                        drawContent()
                                        drawRect(brush = Brush.sweepGradient(rgbWashColors))
                                    }.border(
                                        width = 2.4.dp,
                                        brush = Brush.sweepGradient(animatedBorderColors),
                                        shape = bubbleShape,
                                    )
                                } else it
                            }
                            .combinedClickable(
                                onClick = {
                                    if (message.status == MessageDeliveryStatus.FAILED) {
                                        onFailedTap()
                                    } else if (standaloneLocation != null) {
                                        openExternalUrl(context, standaloneLocation.url)
                                    }
                                },
                                onLongClick = onLongPress,
                                onDoubleClick = onReplySwipe,
                            )
                            .widthIn(min = 38.dp)
                            .padding(start = tailPadStart, end = tailPadEnd, top = 8.dp, bottom = 8.dp),
                        contentAlignment = if (cleanedSingle.length <= 3) {
                            Alignment.Center
                        } else if (hasAnyRtl) {
                            AbsoluteAlignment.TopRight
                        } else {
                            AbsoluteAlignment.TopLeft
                        },
                    ) {
                        if (isEmojiOnly) {
                            Text(
                                text = cleanedSingle,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 34.sp, lineHeight = 38.sp),
                                color = textColor,
                            )
                        } else if (standaloneLocation != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (message.isOutgoing) Color.White.copy(alpha = 0.22f)
                                            else Color(0xFF34C759).copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = strings.attachmentLocation,
                                        tint = if (message.isOutgoing) Color.White else Color(0xFF34C759),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = standaloneLocation.displayUrl,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            textDecoration = TextDecoration.Underline,
                                            textDirection = TextDirection.Ltr,
                                        ),
                                        color = linkColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!standaloneLocation.coords.isNullOrBlank()) {
                                        Text(
                                            text = standaloneLocation.coords,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                textDirection = TextDirection.Ltr,
                                            ),
                                            color = textColor.copy(alpha = 0.78f),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        } else {
                            // Single Text with per-line ParagraphStyle ensures every line shares one exact layout edge
                            // while isolating & linking URLs so they open cleanly and never flip in Persian text.
                            val annotated = remember(message.body, highlightQuery, isActiveSearchMatch, linkColor) {
                                buildFormattedBubbleText(
                                    rawBody = message.body,
                                    highlightQuery = highlightQuery,
                                    isActiveMatch = isActiveSearchMatch,
                                    linkColor = linkColor,
                                    onOpenUrl = { url -> openExternalUrl(context, url) },
                                )
                            }
                            Text(
                                text = annotated,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = textColor,
                            )
                        }
                    }

                    // Corner Tapback Badge
                    message.reactionEmoji?.let { emoji ->
                        TapbackBadge(
                            emoji = emoji,
                            isOutgoing = message.isOutgoing,
                            modifier = Modifier
                                .align(if (message.isOutgoing) Alignment.TopStart else Alignment.TopEnd)
                                .offset(
                                    x = if (message.isOutgoing) (-8).dp else 8.dp,
                                    y = (-12).dp,
                                ),
                        )
                    }
                }
            }
        }

        // Clean minimal iOS delivery status under latest outgoing or failed messages
        if (message.status == MessageDeliveryStatus.FAILED) {
            Text(
                text = strings.failed,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = colors.destructive,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onFailedTap)
                    .padding(top = 3.dp, end = 6.dp, start = 6.dp, bottom = 1.dp),
            )
        } else if (isLastOutgoing) {
            val simSuffix = if (activeSims.size >= 2 && message.subId >= 0) {
                activeSims.firstOrNull { it.subscriptionId == message.subId }?.let { " · ${it.preferredDisplayLabel(strings.simPrefix)}" }.orEmpty()
            } else ""
            val statusLabel = when (message.status) {
                MessageDeliveryStatus.SENDING -> strings.sending
                MessageDeliveryStatus.DELIVERED -> strings.delivered
                MessageDeliveryStatus.SENT -> strings.sent
                else -> ""
            }
            if (statusLabel.isNotEmpty()) {
                Text(
                    text = statusLabel + simSuffix,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.secondaryLabel,
                    modifier = Modifier.padding(top = 3.dp, end = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp), color = tint, modifier = Modifier.weight(1f))
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
    }
}

private data class Particle(
    val xFrac: Float,
    val startY: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotation: Float,
    val spin: Float,
)

@Composable
private fun SendEffectOverlay(effect: SendEffect) {
    val progress = remember { Animatable(0f) }
    val particles = remember(effect) {
        val rng = Random(System.currentTimeMillis())
        val palette = if (effect == SendEffect.HEARTS) {
            listOf(Color(0xFFFF2D55), Color(0xFFFF375F), Color(0xFFFF6482), Color(0xFFFF9F0A))
        } else {
            listOf(Color(0xFF007AFF), Color(0xFF34C759), Color(0xFFFFCC00), Color(0xFFFF2D55), Color(0xFFAF52DE), Color(0xFF5AC8FA))
        }
        List(42) {
            Particle(
                xFrac = rng.nextFloat(),
                startY = -rng.nextFloat() * 0.6f,
                speed = 0.7f + rng.nextFloat() * 0.9f,
                size = 10f + rng.nextFloat() * 14f,
                color = palette[rng.nextInt(palette.size)],
                rotation = rng.nextFloat() * 360f,
                spin = (rng.nextFloat() - 0.5f) * 420f,
            )
        }
    }

    LaunchedEffect(effect) {
        progress.animateTo(1f, tween(1700))
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = (1f - t).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = p.xFrac * size.width
            val y = (p.startY + t * p.speed * 1.45f) * size.height
            if (y in -40f..(size.height + 40f)) {
                rotate(degrees = p.rotation + t * p.spin, pivot = Offset(x, y)) {
                    if (effect == SendEffect.HEARTS) {
                        val s = p.size * 0.9f
                        val heartPath = androidx.compose.ui.graphics.Path().apply {
                            moveTo(x, y + s * 0.35f)
                            cubicTo(x - s * 0.65f, y - s * 0.25f, x - s * 0.85f, y - s * 0.85f, x, y - s * 0.35f)
                            cubicTo(x + s * 0.85f, y - s * 0.85f, x + s * 0.65f, y - s * 0.25f, x, y + s * 0.35f)
                            close()
                        }
                        drawPath(heartPath, color = p.color.copy(alpha = alpha))
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(x, y),
                            size = Size(p.size, p.size * 0.55f),
                        )
                    }
                }
            }
        }
    }
}

private fun containsRtlScript(text: String): Boolean =
    text.any { ch ->
        ch in '\u0600'..'\u06FF' ||
            ch in '\uFB50'..'\uFDFF' ||
            ch in '\uFE70'..'\uFEFF'
    }

private val INVISIBLE_BIDI_REGEX = Regex("""[\u200B\u200E\u200F\u202A-\u202E\u2066-\u2069]""")
private val INLINE_LTR_TOKEN_REGEX = Regex("""(https?://\S+|geo:\S+|\*[0-9*]+#|\b\d{4}-\d{2}-\d{2}\b|\b\d{1,2}:\d{2}(?::\d{2})?\b)""")
private val CLICKABLE_URL_REGEX = Regex("""(https?://[^\s\u2066-\u2069]+|geo:[^\s\u2066-\u2069]+)""")
private val STANDALONE_LOCATION_REGEX = Regex("""^📍?\s*(https?://maps\.google\.com/\?q=([-\d.]+,[-\d.]+)|https?://maps\.app\.goo\.gl/\S+|geo:([-\d.]+,[-\d.]+).*)$""", RegexOption.IGNORE_CASE)

private data class ParsedLocationMessage(
    val url: String,
    val displayUrl: String,
    val coords: String?,
)

private fun parseStandaloneLocationLink(cleaned: String): ParsedLocationMessage? {
    val m = STANDALONE_LOCATION_REGEX.matchEntire(cleaned.trim()) ?: return null
    val url = m.groupValues[1].trim()
    val coords = m.groupValues[2].ifBlank { m.groupValues[3] }.takeIf { it.isNotBlank() }?.replace(",", ", ")
    val display = if (url.startsWith("geo:", ignoreCase = true)) "Open Map" else "maps.google.com"
    return ParsedLocationMessage(url = url, displayUrl = display, coords = coords)
}

private fun openExternalUrl(context: Context, rawUrl: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

private fun isLocationProviderEnabled(context: Context): Boolean {
    return try {
        val lm = context.getSystemService(LocationManager::class.java) ?: return false
        lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    } catch (_: Exception) {
        false
    }
}

private fun cleanLineForDisplay(raw: String): String = raw
    .replace("\r", "")
    .replace('\t', ' ')
    .replace('\u00A0', ' ')
    .replace(INVISIBLE_BIDI_REGEX, "")
    .trim()

private fun isolateLtrTokensInRtlLine(line: String): String =
    INLINE_LTR_TOKEN_REGEX.replace(line) { match -> "\u2066${match.value}\u2069" }

private fun buildFormattedBubbleText(
    rawBody: String,
    highlightQuery: String = "",
    isActiveMatch: Boolean = false,
    linkColor: Color? = null,
    onOpenUrl: ((String) -> Unit)? = null,
) = buildAnnotatedString {
    val cleanedLines = rawBody.split('\n').map(::cleanLineForDisplay)
    val hasAnyRtl = containsRtlScript(cleanedLines.joinToString("\n"))
    val matchBg = if (isActiveMatch) Color(0xFFFFD60A).copy(alpha = 0.72f) else Color(0xFFFFD60A).copy(alpha = 0.30f)
    val matchFg = Color(0xFF1C1C1E)
    cleanedLines.forEach { rawLine ->
        val lineIsRtl = if (rawLine.isBlank()) hasAnyRtl else containsRtlScript(rawLine)
        val displayLine = if (lineIsRtl) {
            isolateLtrTokensInRtlLine(rawLine)
        } else {
            rawLine
        }
        val textToAppend = displayLine.ifEmpty { " " }
        val paraStart = length
        // ParagraphStyle already separates consecutive paragraphs cleanly — no extra append('\n') needed
        withStyle(
            ParagraphStyle(
                textAlign = if (hasAnyRtl) TextAlign.Right else TextAlign.Left,
                textDirection = if (lineIsRtl) TextDirection.Rtl else TextDirection.Ltr,
                lineHeight = 22.sp,
            )
        ) {
            append(textToAppend)
        }
        if (linkColor != null && displayLine.isNotEmpty()) {
            CLICKABLE_URL_REGEX.findAll(textToAppend).forEach { match ->
                val rawUrl = match.value.trimEnd('.', ',', ';', ')', ']', '»', '”', '"')
                if (rawUrl.isNotBlank()) {
                    val endIdx = paraStart + match.range.first + rawUrl.length
                    addLink(
                        url = LinkAnnotation.Url(
                            url = rawUrl,
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = linkColor,
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                            linkInteractionListener = if (onOpenUrl != null) {
                                { _ -> onOpenUrl(rawUrl) }
                            } else null,
                        ),
                        start = paraStart + match.range.first,
                        end = endIdx.coerceAtMost(length),
                    )
                }
            }
        }
        if (highlightQuery.isNotBlank() && displayLine.isNotEmpty()) {
            val ranges = findNormalizedMatchRanges(textToAppend, highlightQuery)
            ranges.forEach { range ->
                addStyle(
                    style = SpanStyle(
                        background = matchBg,
                        color = matchFg,
                        fontWeight = if (isActiveMatch) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    start = paraStart + range.first,
                    end = paraStart + (range.last + 1).coerceAtMost(textToAppend.length),
                )
            }
        }
    }
}

private fun normalizeSearchChar(ch: Char): Char? = when (ch) {
    '\u200B', '\u200E', '\u200F', '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
    '\u2066', '\u2067', '\u2068', '\u2069', '\r' -> null
    'ي', 'ى', 'ئ' -> 'ی'
    'ك' -> 'ک'
    'أ', 'إ', 'آ' -> 'ا'
    'ة' -> 'ه'
    in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
    in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
    else -> ch.lowercaseChar()
}

internal fun normalizeSearchText(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        normalizeSearchChar(ch)?.let { sb.append(it) }
    }
    return sb.toString().trim()
}

internal fun findNormalizedMatchRanges(text: String, query: String): List<IntRange> {
    val normQuery = normalizeSearchText(query)
    if (normQuery.isEmpty() || text.isEmpty()) return emptyList()
    val normChars = StringBuilder(text.length)
    val origIndices = IntArray(text.length)
    var normLen = 0
    for (i in text.indices) {
        val mapped = normalizeSearchChar(text[i])
        if (mapped != null) {
            normChars.append(mapped)
            origIndices[normLen] = i
            normLen++
        }
    }
    val normText = normChars.toString()
    val ranges = mutableListOf<IntRange>()
    var searchFrom = 0
    while (searchFrom <= normText.length - normQuery.length) {
        val found = normText.indexOf(normQuery, startIndex = searchFrom)
        if (found < 0) break
        val origStart = origIndices[found]
        val origEnd = origIndices[found + normQuery.length - 1]
        ranges.add(origStart..origEnd)
        searchFrom = found + normQuery.length
    }
    return ranges
}

@Composable
private fun PlusActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = LocalIosColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (colors.isDark) colors.secondaryCard else colors.groupedBackground,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ScheduleOptionRow(
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = Color(0xFFFF9500),
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.label,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.tertiaryLabel,
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun formatShortDateTime(millis: Long): String {
    return try {
        android.text.format.DateFormat.format("MMM d, HH:mm", millis).toString()
    } catch (_: Exception) {
        ""
    }
}

private fun readContactCardFromUri(context: Context, contactUri: Uri): String? {
    return try {
        val resolver = context.contentResolver
        var name = ""
        var phone = ""
        resolver.query(
            contactUri,
            arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { c ->
            if (c.moveToFirst()) {
                val id = c.getString(0)
                name = c.getString(1).orEmpty().trim()
                if (id != null && ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                    resolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(id),
                        null,
                    )?.use { pc ->
                        if (pc.moveToFirst()) {
                            phone = pc.getString(0).orEmpty().trim()
                        }
                    }
                }
            }
        }
        when {
            name.isNotBlank() && phone.isNotBlank() -> "$name\n$phone"
            phone.isNotBlank() -> phone
            name.isNotBlank() -> name
            else -> null
        }
    } catch (_: Exception) {
        null
    }
}

private fun fetchBestLocationLink(context: Context, onResult: (String?) -> Unit) {
    try {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) {
            onResult(null)
            return
        }
        val lm = context.getSystemService(LocationManager::class.java)
        if (lm == null) {
            onResult(null)
            return
        }
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        var best: Location? = null
        for (p in providers) {
            try {
                val loc = lm.getLastKnownLocation(p)
                if (loc != null && (best == null || loc.time > best.time)) {
                    best = loc
                }
            } catch (_: Exception) {
            }
        }
        if (best != null) {
            val lat = String.format(Locale.US, "%.6f", best.latitude)
            val lng = String.format(Locale.US, "%.6f", best.longitude)
            onResult("📍 https://maps.google.com/?q=$lat,$lng")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activeProvider = when {
                hasFine && lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }
            if (activeProvider != null) {
                lm.getCurrentLocation(activeProvider, null, ContextCompat.getMainExecutor(context)) { loc ->
                    if (loc != null) {
                        val lat = String.format(Locale.US, "%.6f", loc.latitude)
                        val lng = String.format(Locale.US, "%.6f", loc.longitude)
                        onResult("📍 https://maps.google.com/?q=$lat,$lng")
                    } else {
                        onResult(null)
                    }
                }
                return
            }
        }
        onResult(null)
    } catch (_: Exception) {
        onResult(null)
    }
}

@Composable
private fun ChatGlassScrollbar(
    listState: LazyListState,
    accentColor: Color,
    getMessageTimestamp: (Int) -> Long? = { null },
    modifier: Modifier = Modifier,
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    var dragThumbTopPx by remember { mutableFloatStateOf(0f) }
    var activeScrollJob by remember { mutableStateOf<Job?>(null) }

    val isScrolling = listState.isScrollInProgress
    LaunchedEffect(isScrolling, isDragging) {
        if (isScrolling || isDragging) {
            visible = true
        } else {
            delay(1150)
            visible = false
        }
    }

    val scrollbarAlpha by animateFloatAsState(
        targetValue = if (visible || isDragging) 1f else 0f,
        animationSpec = tween(durationMillis = if (visible || isDragging) 130 else 320),
        label = "chat_scrollbar_alpha",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 7.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.78f),
        label = "chat_scrollbar_width",
    )

    val layoutInfo = listState.layoutInfo
    val totalItems = layoutInfo.totalItemsCount
    val liveVisibleCount = layoutInfo.visibleItemsInfo.size
    if (totalItems <= liveVisibleCount || liveVisibleCount == 0) return

    // Lock visible item count while dragging so differing message heights never oscillate scroll targets
    var lockedVisibleCount by remember { mutableIntStateOf(liveVisibleCount) }
    if (!isDragging) {
        lockedVisibleCount = liveVisibleCount
    }
    val stableVisibleCount = if (isDragging) lockedVisibleCount else liveVisibleCount
    val maxScrollIndex = (totalItems - stableVisibleCount).coerceAtLeast(1)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .width(if (visible || isDragging) 160.dp else 18.dp),
    ) {
        val trackHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val minThumbPx = with(density) { 32.dp.toPx() }
        val maxThumbPx = (trackHeightPx * 0.38f).coerceAtLeast(minThumbPx)
        val thumbHeightPx = ((stableVisibleCount.toFloat() / totalItems.toFloat()) * trackHeightPx)
            .coerceIn(minThumbPx, maxThumbPx)
        val availableRangePx = (trackHeightPx - thumbHeightPx).coerceAtLeast(1f)

        val liveFractionFromBottom = when {
            !listState.canScrollBackward -> 0f
            !listState.canScrollForward -> 1f
            else -> {
                val firstInfo = layoutInfo.visibleItemsInfo.firstOrNull()
                val subFraction = if (firstInfo != null && firstInfo.size > 0) {
                    (-firstInfo.offset.toFloat() / firstInfo.size.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                ((listState.firstVisibleItemIndex.toFloat() + subFraction) / maxScrollIndex.toFloat())
                    .coerceIn(0f, 1f)
            }
        }
        val liveThumbTopPx = (1f - liveFractionFromBottom) * availableRangePx
        val thumbOffsetPx = if (isDragging) {
            dragThumbTopPx.coerceIn(0f, availableRangePx).roundToInt()
        } else {
            liveThumbTopPx.roundToInt()
        }

        val currentAvailableRangePx by rememberUpdatedState(availableRangePx)
        val currentThumbHeightPx by rememberUpdatedState(thumbHeightPx)
        val currentLiveThumbTopPx by rememberUpdatedState(liveThumbTopPx)
        val currentTotalItems by rememberUpdatedState(totalItems)
        val currentMaxScrollIndex by rememberUpdatedState(maxScrollIndex)
        val currentCanInteract by rememberUpdatedState(visible || isDragging)

        fun scrollListForThumbTop(topPx: Float) {
            val range = currentAvailableRangePx.coerceAtLeast(1f)
            val fracFromBottom = 1f - (topPx / range).coerceIn(0f, 1f)
            val lastIdx = (currentTotalItems - 1).coerceAtLeast(0)
            val targetIdx = when {
                fracFromBottom >= 0.992f -> lastIdx
                fracFromBottom <= 0.008f -> 0
                else -> (fracFromBottom * currentMaxScrollIndex).roundToInt().coerceIn(0, lastIdx)
            }
            activeScrollJob?.cancel()
            activeScrollJob = scope.launch {
                listState.scrollToItem(targetIdx)
            }
        }

        val thumbColor = when {
            isDragging -> accentColor.copy(alpha = 0.95f)
            colors.isDark -> Color.White.copy(alpha = 0.40f)
            else -> Color.Black.copy(alpha = 0.30f)
        }

        val centerVisibleRevIdx by remember {
            derivedStateOf {
                val info = listState.layoutInfo.visibleItemsInfo
                if (info.isEmpty()) listState.firstVisibleItemIndex
                else info[info.size / 2].index
            }
        }
        val dragTimestamp = if (isDragging) getMessageTimestamp(centerVisibleRevIdx) else null
        val dragDateLabel = remember(dragTimestamp, strings) {
            dragTimestamp?.let { formatChatHeaderDate(it, strings) }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrollbarAlpha },
        ) {
            // Floating frosted date pill beside the thumb while actively dragging
            if (isDragging && !dragDateLabel.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = if (colors.isDark) Color(0xFF28282E).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.94f),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset {
                            IntOffset(
                                x = with(density) { -30.dp.roundToPx() },
                                y = (thumbOffsetPx + ((thumbHeightPx - with(density) { 26.dp.toPx() }) / 2f))
                                    .roundToInt()
                                    .coerceIn(0, (trackHeightPx - with(density) { 28.dp.toPx() }).roundToInt().coerceAtLeast(0)),
                            )
                        }
                        .border(
                            width = 0.6.dp,
                            color = if (colors.isDark) Color.White.copy(alpha = 0.16f) else colors.separator.copy(alpha = 0.38f),
                            shape = CircleShape,
                        ),
                ) {
                    Text(
                        text = dragDateLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.label,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Dedicated 42.dp right-edge drag handle strip (never restarts mid-drag!)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxHeight()
                    .width(if (currentCanInteract) 42.dp else 0.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { startOffset ->
                                if (!currentCanInteract) return@detectVerticalDragGestures
                                isDragging = true
                                val initialTop = (startOffset.y - currentThumbHeightPx / 2f)
                                    .coerceIn(0f, currentAvailableRangePx)
                                dragThumbTopPx = initialTop
                                scrollListForThumbTop(initialTop)
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false },
                            onVerticalDrag = { change, dragAmount ->
                                if (!isDragging) {
                                    dragThumbTopPx = currentLiveThumbTopPx
                                    isDragging = true
                                }
                                change.consume()
                                val nextTop = (dragThumbTopPx + dragAmount).coerceIn(0f, currentAvailableRangePx)
                                dragThumbTopPx = nextTop
                                scrollListForThumbTop(nextTop)
                            },
                        )
                    },
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset { IntOffset(0, thumbOffsetPx) }
                        .width(thumbWidth)
                        .height(with(density) { thumbHeightPx.toDp() })
                        .clip(CircleShape)
                        .background(thumbColor)
                        .border(
                            width = 0.5.dp,
                            color = if (colors.isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.48f),
                            shape = CircleShape,
                        ),
                )
            }
        }
    }
}


