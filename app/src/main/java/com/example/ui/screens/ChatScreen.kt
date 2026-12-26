package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BubbleStyle
import com.example.sms.MessageDeliveryStatus
import com.example.sms.SendEffect
import com.example.sms.SimCardInfo
import com.example.sms.SmsMessageItem
import com.example.sms.TapbackEmojis
import com.example.ui.components.ChatWallpaper
import com.example.ui.components.ChatWallpaperBackground
import com.example.ui.components.IosAvatar
import com.example.ui.components.IosBubbleShape
import com.example.ui.components.IosInsetDivider
import com.example.ui.components.TapbackBadge
import com.example.ui.components.formatChatHeaderDate
import com.example.ui.components.formatShortTime
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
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
    activeSims: List<SimCardInfo>,
    defaultSmsSubId: Int,
    preferredSubId: Int,
    chatBackgroundKey: String? = null,
    initialHighlightMessageId: Long? = null,
    initialSearchQuery: String? = null,
    activeEffect: SendEffect?,
    onClearEffect: () -> Unit,
    onBack: () -> Unit,
    onOpenContactInfo: () -> Unit,
    onSendMessage: (body: String, subId: Int, replyTo: SmsMessageItem?, effect: SendEffect) -> Unit,
    onSaveDraft: (String) -> Unit,
    onSelectSim: (Int) -> Unit,
    onReactMessage: (SmsMessageItem, String, Int) -> Unit,
    onDeleteMessage: (SmsMessageItem) -> Unit,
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

    // Auto-scroll to active search hit smoothly
    LaunchedEffect(isLoaded, isSearchActive, searchMatchIndices, activeMatchPos) {
        if (isLoaded && isSearchActive && activeMatchPos in searchMatchIndices.indices) {
            val targetIdx = searchMatchIndices[activeMatchPos]
            if (targetIdx in messages.indices) {
                listState.animateScrollToItem(targetIdx)
            }
        }
    }

    // Auto-focus in-chat search field when opened via search button (not when jumping directly from global hit)
    LaunchedEffect(isSearchActive) {
        if (isSearchActive && initialHighlightMessageId == null) {
            delay(80)
            try {
                searchFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    BackHandler {
        when {
            selectedMessageForTapback != null -> selectedMessageForTapback = null
            failedMessageForSheet != null -> failedMessageForSheet = null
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
    var selectedSubId by remember(preferredSubId, defaultSmsSubId, activeSims) {
        mutableStateOf(
            when {
                preferredSubId >= 0 && activeSims.any { it.subscriptionId == preferredSubId } -> preferredSubId
                defaultSmsSubId >= 0 && activeSims.any { it.subscriptionId == defaultSmsSubId } -> defaultSmsSubId
                else -> activeSims.firstOrNull()?.subscriptionId ?: -1
            }
        )
    }

    // Swipe-to-reveal timestamp offset
    val timestampRevealPx = remember { Animatable(0f) }
    val maxRevealPx = with(density) { 58.dp.toPx() }

    val effectiveBubbleStyle = when (threadBubbleOverride) {
        BubbleStyle.SMS_GREEN.key -> BubbleStyle.SMS_GREEN
        BubbleStyle.IOS_BLUE.key -> BubbleStyle.IOS_BLUE
        else -> globalBubbleStyle
    }
    // Mobile carriers cannot receive SMS replies to alphabetic sender IDs like "My_irancel".
    val isSenderIdOnly = remember(address) {
        address.any { it.isLetter() }
    }

    val outgoingBrush = if (effectiveBubbleStyle == BubbleStyle.SMS_GREEN) {
        Brush.verticalGradient(listOf(colors.accentGreenTop, colors.accentGreen))
    } else {
        Brush.verticalGradient(listOf(colors.accentBlueTop, colors.accentBlue))
    }
    val sendAccent = if (effectiveBubbleStyle == BubbleStyle.SMS_GREEN) colors.accentGreen else colors.accentBlue

    // Open instantaneously at the latest message; skip auto-jump when opening at a search result
    var hasPositionedBottom by remember(threadId) { mutableStateOf(false) }
    var lastObservedCount by remember(threadId) { mutableStateOf(0) }
    LaunchedEffect(threadId, messages.size) {
        if (messages.isNotEmpty()) {
            if (!hasPositionedBottom) {
                if (initialHighlightMessageId == null && !isSearchActive) {
                    listState.scrollToItem(messages.lastIndex, scrollOffset = 10_000)
                }
                hasPositionedBottom = true
            } else if (messages.size > lastObservedCount && !isSearchActive) {
                listState.animateScrollToItem(messages.lastIndex, scrollOffset = 10_000)
            }
            lastObservedCount = messages.size
        }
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
    var topBarHeightDp by remember { mutableStateOf(96.dp) }
    var bottomBarHeightDp by remember { mutableStateOf(64.dp) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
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
                                        val next = (timestampRevealPx.value + revealDelta).coerceIn(0f, maxRevealPx)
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
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = topBarHeightDp + 10.dp,
                            bottom = bottomBarHeightDp + 10.dp,
                        ),
                    ) {
                        itemsIndexed(
                            items = messages,
                            key = { idx, msg -> if (msg.id > 0L) "id_${msg.id}" else "tmp_${idx}_${msg.timestamp}" },
                        ) { index, msg ->
                            val prev = messages.getOrNull(index - 1)
                            val next = messages.getOrNull(index + 1)

                            val showDateSeparator = prev == null || (msg.timestamp - prev.timestamp) > 45 * 60_000L
                            val isLastInGroup = next == null ||
                                next.isOutgoing != msg.isOutgoing ||
                                (next.timestamp - msg.timestamp) > 5 * 60_000L
                            val isFirstInGroup = prev == null ||
                                prev.isOutgoing != msg.isOutgoing ||
                                showDateSeparator ||
                                (msg.timestamp - prev.timestamp) > 5 * 60_000L

                            Column(modifier = Modifier.animateItem()) {
                                if (showDateSeparator) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = if (index == 0) 2.dp else 14.dp, bottom = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        val dateContent: @Composable () -> Unit = {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = if (activeWallpaper.hasTint) {
                                                    Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                } else Modifier,
                                            ) {
                                                if (index == 0) {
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
                                    revealFraction = (timestampRevealPx.value / maxRevealPx).coerceIn(0f, 1f),
                                    isLastOutgoing = msg.id == lastOutgoingId,
                                    activeSims = activeSims,
                                    highlightQuery = if (isSearchActive) chatSearchQuery else "",
                                    isActiveSearchMatch = isSearchActive && searchMatchIndices.getOrNull(activeMatchPos) == index,
                                    onLongPress = { selectedMessageForTapback = msg },
                                    onReplySwipe = { replyingTo = msg },
                                    onFailedTap = {
                                        showTechnicalErrorDetails = false
                                        failedMessageForSheet = msg
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Floating frosted-glass iOS Chat Header
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        topBarHeightDp = with(density) { size.height.toDp() }
                    }
                    .hazeEffect(state = hazeState, style = glassBarStyle)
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
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.14f) else colors.separator.copy(alpha = 0.45f),
                )
            }

            // Floating frosted-glass Bottom Sheet (reply bar + sender warning + SIM pills + slim composer)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        bottomBarHeightDp = with(density) { size.height.toDp() }
                    }
                    .hazeEffect(state = hazeState, style = glassBarStyle),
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
                            val cleanSimLabel = remember(sim) {
                                val disp = sim.displayName.trim()
                                val carr = sim.carrierName.trim()
                                when {
                                    disp.isNotBlank() && carr.isNotBlank() && disp.contains(carr, ignoreCase = true) -> carr
                                    disp.isNotBlank() && carr.isNotBlank() && carr.contains(disp, ignoreCase = true) -> carr
                                    carr.isNotBlank() -> carr
                                    disp.isNotBlank() -> disp
                                    else -> "${strings.simPrefix} ${sim.slotIndex + 1}"
                                }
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
                val previewFormatted = remember(target.body) { buildFormattedBubbleText(target.body) }
                val previewScroll = rememberScrollState()
                val tailPadStart = if (!target.isOutgoing) 18.dp else 13.dp
                val tailPadEnd = if (target.isOutgoing) 18.dp else 13.dp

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
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .widthIn(max = 320.dp),
                        horizontalAlignment = if (target.isOutgoing) Alignment.End else Alignment.Start,
                    ) {
                        // Tapback Emoji Pill
                        Surface(
                            modifier = Modifier
                                .shadow(12.dp, CircleShape)
                                .animateEnterExit(enter = scaleIn(spring(dampingRatio = 0.62f))),
                            shape = CircleShape,
                            color = colors.tapbackPillBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TapbackEmojis.forEach { emoji ->
                                    val isActive = target.reactionEmoji == emoji
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isActive) colors.accentBlue else Color.Transparent)
                                            .clickable {
                                                onReactMessage(target, emoji, selectedSubId)
                                                selectedMessageForTapback = null
                                            }
                                            .testTag("tapback_$emoji"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(text = emoji, fontSize = 22.sp)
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
                                    else it.background(colors.incomingBubble)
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
                                color = if (target.isOutgoing) Color.White else colors.incomingText,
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

        // Fullscreen Confetti / Hearts effect overlay
        if (activeEffect == SendEffect.CONFETTI || activeEffect == SendEffect.HEARTS) {
            SendEffectOverlay(effect = activeEffect)
        }
    }

    // '+' Quick Replies & Effects Sheet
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
                Text(
                    text = strings.quickReplies,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.label,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                strings.quickTemplates.forEach { tpl ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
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
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
                if (draft.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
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
                Spacer(Modifier.height(16.dp))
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
                                text = "${strings.sendWithOtherSim} ${otherSim.displayName}",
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleRow(
    message: SmsMessageItem,
    showTail: Boolean,
    outgoingBrush: Brush,
    revealFraction: Float,
    isLastOutgoing: Boolean,
    activeSims: List<SimCardInfo>,
    highlightQuery: String = "",
    isActiveSearchMatch: Boolean = false,
    onLongPress: () -> Unit,
    onReplySwipe: () -> Unit,
    onFailedTap: () -> Unit,
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val layoutDirection = LocalLayoutDirection.current
    val bubbleShape = remember(message.isOutgoing, showTail) {
        IosBubbleShape(isOutgoing = message.isOutgoing, showTail = showTail)
    }

    val slideDp = ((if (layoutDirection == LayoutDirection.Rtl) 48f else -48f) * revealFraction).dp
    // Match constant tailWidthDp reservation in IosBubbleShape so consecutive bubble text never shifts sideways
    val tailPadStart = if (!message.isOutgoing) 18.dp else 13.dp
    val tailPadEnd = if (message.isOutgoing) 18.dp else 13.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (message.reactionEmoji != null) 10.dp else 0.dp),
        horizontalAlignment = if (message.isOutgoing) Alignment.End else Alignment.Start,
    ) {
        // Inline Reply Quote Preview above bubble
        if (!message.replyToPreview.isNullOrBlank()) {
            val quoteHasRtl = remember(message.replyToPreview) { containsRtlScript(message.replyToPreview) }
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .widthIn(max = 220.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(colors.tertiaryLabel),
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
            // Revealed timestamp tucked on the trailing edge
            if (revealFraction > 0.05f) {
                Text(
                    text = formatShortTime(message.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryLabel.copy(alpha = revealFraction),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp),
                )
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
                    modifier = Modifier.widthIn(max = 274.dp),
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
                    val textColor = (if (message.isOutgoing) Color.White else colors.incomingText).copy(alpha = contentAlpha)

                    Box(
                        modifier = Modifier
                            .clip(bubbleShape)
                            .let {
                                if (message.isOutgoing) it.background(outgoingBrush)
                                else it.background(colors.incomingBubble)
                            }
                            .combinedClickable(
                                onClick = {
                                    if (message.status == MessageDeliveryStatus.FAILED) onFailedTap()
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
                        } else {
                            // Single Text with per-line ParagraphStyle ensures every line shares one exact layout edge
                            // while isolating URLs, USSD codes (*9*4#), dates and times so they never flip in Persian text.
                            val annotated = remember(message.body, highlightQuery, isActiveSearchMatch) {
                                buildFormattedBubbleText(
                                    rawBody = message.body,
                                    highlightQuery = highlightQuery,
                                    isActiveMatch = isActiveSearchMatch,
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
                activeSims.firstOrNull { it.subscriptionId == message.subId }?.let { " · ${strings.simPrefix} ${it.slotIndex + 1}" }.orEmpty()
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
