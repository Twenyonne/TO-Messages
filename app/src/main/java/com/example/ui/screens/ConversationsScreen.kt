package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sms.ConversationItem
import com.example.ui.components.IosAvatar
import com.example.ui.components.IosInsetDivider
import com.example.ui.components.IosSearchBar
import com.example.ui.components.formatRelativeTimestamp
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import com.example.ui.viewmodel.ConversationFilter
import com.example.ui.viewmodel.MessageSearchResultItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationsScreen(
    conversations: List<ConversationItem>,
    isLoaded: Boolean,
    searchQuery: String,
    filter: ConversationFilter,
    hasSmsPermissions: Boolean,
    isDefaultSmsApp: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ConversationFilter) -> Unit,
    onOpenFilters: () -> Unit,
    onConversationClick: (ConversationItem) -> Unit,
    onNewMessage: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestPermissions: () -> Unit,
    onRequestDefaultSms: () -> Unit,
    onTogglePin: (ConversationItem) -> Unit,
    onToggleMute: (ConversationItem) -> Unit,
    onDeleteThread: (ConversationItem) -> Unit,
    onDeleteMultiple: (Set<Long>) -> Unit,
    onMarkRead: (Long, Boolean) -> Unit,
    messageSearchResults: List<com.example.ui.viewmodel.MessageSearchResultItem> = emptyList(),
    onMessageResultClick: (com.example.ui.viewmodel.MessageSearchResultItem) -> Unit = {},
    initialScrollIndex: Int = 0,
    initialScrollOffset: Int = 0,
    onScrollPositionChanged: (Int, Int) -> Unit = { _, _ -> },
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialScrollIndex,
        initialFirstVisibleItemScrollOffset = initialScrollOffset,
    )
    val currentOnScrollPositionChanged by rememberUpdatedState(onScrollPositionChanged)
    LaunchedEffect(listState) {
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.layoutInfo.totalItemsCount,
            )
        }.collect { (idx, off, total) ->
            if (total > 1) {
                currentOnScrollPositionChanged(idx, off)
            }
        }
    }
    val showCollapsedTitle by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 70 }
    }

    var isEditMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var pendingDeleteSingle by remember { mutableStateOf<ConversationItem?>(null) }
    var pendingDeleteBulk by remember { mutableStateOf(false) }

    androidx.activity.compose.BackHandler(
        enabled = isEditMode || searchQuery.isNotEmpty() || filter != ConversationFilter.ALL
    ) {
        when {
            isEditMode -> {
                isEditMode = false
                selectedIds = emptySet()
            }
            searchQuery.isNotEmpty() -> onSearchChange("")
            filter != ConversationFilter.ALL -> onFilterChange(ConversationFilter.ALL)
        }
    }

    val filteredConversations = remember(conversations, searchQuery, filter) {
        val q = searchQuery.trim().lowercase()
        conversations.filter { item ->
            val matchesFilter = when (filter) {
                ConversationFilter.ALL -> true
                ConversationFilter.UNREAD -> item.unreadCount > 0
                ConversationFilter.KNOWN -> item.isKnownContact
                ConversationFilter.UNKNOWN -> !item.isKnownContact
                ConversationFilter.PINNED -> item.isPinned
            }
            val matchesQuery = q.isEmpty() ||
                item.displayName.lowercase().contains(q) ||
                item.address.lowercase().contains(q) ||
                item.snippet.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val pinnedItems = remember(filteredConversations, searchQuery, filter) {
        if (searchQuery.isBlank() && filter == ConversationFilter.ALL) {
            filteredConversations.filter { it.isPinned }.take(9)
        } else {
            emptyList()
        }
    }

    val listItems = remember(filteredConversations, pinnedItems) {
        val pinnedIds = pinnedItems.map { it.threadId }.toSet()
        filteredConversations.filter { it.threadId !in pinnedIds }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top frosted iOS navigation bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (showCollapsedTitle) colors.barBackground else colors.background)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isEditMode) {
                        TextButton(
                            onClick = {
                                isEditMode = false
                                selectedIds = emptySet()
                            },
                            modifier = Modifier.testTag("edit_button"),
                        ) {
                            Text(
                                text = strings.done,
                                color = colors.accentBlue,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    } else {
                        TextButton(
                            onClick = onOpenFilters,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.testTag("filters_button"),
                        ) {
                            Text(
                                text = strings.filtersTitle,
                                color = colors.accentBlue,
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                            )
                        }
                        TextButton(
                            onClick = { isEditMode = true },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.testTag("edit_button"),
                        ) {
                            Text(
                                text = strings.edit,
                                color = colors.accentBlue,
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showCollapsedTitle,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = strings.messages,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settings,
                            tint = colors.accentBlue,
                            modifier = Modifier.size(23.dp),
                        )
                    }

                    IconButton(
                        onClick = onNewMessage,
                        modifier = Modifier.testTag("compose_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DriveFileRenameOutline,
                            contentDescription = strings.newMessage,
                            tint = colors.accentBlue,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
                if (showCollapsedTitle) {
                    HorizontalDivider(thickness = 0.5.dp, color = colors.separator.copy(alpha = 0.7f))
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = if (isEditMode) 88.dp else 28.dp),
            ) {
                // Collapsible Large Title + Search
                item(key = "header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = strings.messages,
                            style = MaterialTheme.typography.displaySmall,
                            color = colors.label,
                            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
                        )
                        IosSearchBar(
                            query = searchQuery,
                            placeholder = strings.search,
                            onQueryChange = onSearchChange,
                        )
                        Spacer(Modifier.height(10.dp))
                        // Horizontal scrollable iOS filter pills (matching dark-three reference)
                        val unreadTotal = conversations.count { it.unreadCount > 0 }
                        val pillSpecs = listOf(
                            Triple(ConversationFilter.ALL, strings.allFilter, "filter_all"),
                            Triple(
                                ConversationFilter.UNREAD,
                                if (unreadTotal > 0) "${strings.unreadFilter} ($unreadTotal)" else strings.unreadFilter,
                                "filter_unread",
                            ),
                            Triple(ConversationFilter.KNOWN, strings.knownFilter, "filter_known"),
                            Triple(ConversationFilter.UNKNOWN, strings.unknownFilter, "filter_unknown"),
                            Triple(ConversationFilter.PINNED, strings.pinnedFilter, "filter_pinned"),
                        )
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(pillSpecs, key = { it.third }) { (f, label, tag) ->
                                FilterPill(
                                    label = label,
                                    selected = filter == f,
                                    onClick = { onFilterChange(f) },
                                    modifier = Modifier.testTag(tag),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                // Permissions or Default SMS Role Banner
                if (!hasSmsPermissions) {
                    item(key = "perm_banner") {
                        SetupBannerCard(
                            title = strings.permissionsBannerTitle,
                            body = strings.permissionsBannerBody,
                            buttonLabel = strings.grantAccess,
                            accent = colors.accentBlue,
                            onClick = onRequestPermissions,
                        )
                    }
                } else if (!isDefaultSmsApp) {
                    item(key = "default_banner") {
                        SetupBannerCard(
                            title = strings.defaultSmsBannerTitle,
                            body = strings.defaultSmsBannerBody,
                            buttonLabel = strings.setAsDefault,
                            accent = colors.accentGreen,
                            onClick = onRequestDefaultSms,
                        )
                    }
                }

                // Pinned Grid (iOS 17/18 style)
                if (pinnedItems.isNotEmpty()) {
                    item(key = "pinned_grid") {
                        PinnedGrid(
                            items = pinnedItems,
                            isEditMode = isEditMode,
                            selectedIds = selectedIds,
                            onItemClick = { item ->
                                if (isEditMode) {
                                    selectedIds = toggleSelection(selectedIds, item.threadId)
                                } else {
                                    onConversationClick(item)
                                }
                            },
                            onItemLongPress = { onTogglePin(it) },
                        )
                    }
                }

                // Loading indicator on first fetch (never flashes "No Messages Yet"!)
                if (!isLoaded && listItems.isEmpty() && pinnedItems.isEmpty()) {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = colors.secondaryLabel,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }

                // Empty State (shown ONLY after SMS database finishes loading and neither chats nor messages match!)
                if (isLoaded && listItems.isEmpty() && pinnedItems.isEmpty() && (searchQuery.isBlank() || messageSearchResults.isEmpty())) {
                    item(key = "empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 36.dp, vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentBlue.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = colors.accentBlue,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) strings.noResults else strings.noMessagesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.label,
                                textAlign = TextAlign.Center,
                            )
                            if (searchQuery.isBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.noMessagesSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryLabel,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                // Chats section label when searching globally
                if (searchQuery.isNotBlank() && listItems.isNotEmpty()) {
                    item(key = "section_chats_header") {
                        Text(
                            text = "${strings.chatsSection} (${listItems.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.secondaryLabel,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
                        )
                    }
                }

                // Conversation rows with swipe gestures
                items(
                    items = listItems,
                    key = { it.threadId },
                ) { item ->
                    val isSelected = item.threadId in selectedIds
                    Column(modifier = Modifier.animateItem()) {
                    if (isEditMode) {
                        ConversationRowContent(
                            item = item,
                            isEditMode = true,
                            isSelected = isSelected,
                            onClick = { selectedIds = toggleSelection(selectedIds, item.threadId) },
                            onLongClick = {},
                        )
                    } else {
                        val swipeState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                when (value) {
                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        onTogglePin(item)
                                        false
                                    }
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        pendingDeleteSingle = item
                                        false
                                    }
                                    SwipeToDismissBoxValue.Settled -> false
                                }
                            }
                        )
                        SwipeToDismissBox(
                            state = swipeState,
                            backgroundContent = {
                                val direction = swipeState.dismissDirection
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            when (direction) {
                                                SwipeToDismissBoxValue.StartToEnd -> Color(0xFFFF9F0A)
                                                SwipeToDismissBoxValue.EndToStart -> colors.destructive
                                                else -> Color.Transparent
                                            }
                                        )
                                        .padding(horizontal = 24.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = when (direction) {
                                        SwipeToDismissBoxValue.StartToEnd -> Arrangement.Start
                                        else -> Arrangement.End
                                    },
                                ) {
                                    if (direction == SwipeToDismissBoxValue.StartToEnd) {
                                        Icon(Icons.Rounded.PushPin, contentDescription = strings.pin, tint = Color.White)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            if (item.isPinned) strings.unpin else strings.pin,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                                        Text(strings.delete, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = Color.White)
                                    }
                                }
                            },
                            content = {
                                ConversationRowContent(
                                    item = item,
                                    isEditMode = false,
                                    isSelected = false,
                                    onClick = { onConversationClick(item) },
                                    onLongClick = { onToggleMute(item) },
                                )
                            },
                        )
                    }
                    IosInsetDivider(startPadding = 78.dp)
                    }
                }

                // Global SMS body matches section (Telegram-style!)
                if (searchQuery.isNotBlank() && messageSearchResults.isNotEmpty()) {
                    item(key = "section_messages_header") {
                        Text(
                            text = "${strings.messagesSection} (${messageSearchResults.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.secondaryLabel,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
                        )
                    }
                    items(
                        items = messageSearchResults,
                        key = { "msg_hit_${it.messageId}" },
                    ) { hit ->
                        Column(modifier = Modifier.animateItem()) {
                            MessageSearchResultRow(
                                item = hit,
                                query = searchQuery,
                                onClick = { onMessageResultClick(hit) },
                            )
                            IosInsetDivider(startPadding = 78.dp)
                        }
                    }
                }
            }

            // Edit Mode Bottom Action Bar
            AnimatedVisibility(visible = isEditMode) {
                Surface(
                    color = colors.barBackground,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        HorizontalDivider(thickness = 0.5.dp, color = colors.separator)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = {
                                    selectedIds.forEach { id -> onMarkRead(id, true) }
                                    isEditMode = false
                                    selectedIds = emptySet()
                                },
                                enabled = selectedIds.isNotEmpty(),
                            ) {
                                Text(strings.markRead, fontWeight = FontWeight.Medium)
                            }
                            Text(
                                text = "${selectedIds.size} ${strings.selectedCountSuffix}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                            )
                            TextButton(
                                onClick = { pendingDeleteBulk = true },
                                enabled = selectedIds.isNotEmpty(),
                            ) {
                                Text(
                                    strings.delete,
                                    color = if (selectedIds.isNotEmpty()) colors.destructive else colors.secondaryLabel,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteSingle?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSingle = null },
            title = { Text(strings.deleteConversationTitle) },
            text = { Text(strings.deleteConversationBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteThread(target)
                        pendingDeleteSingle = null
                    }
                ) {
                    Text(strings.delete, color = colors.destructive, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSingle = null }) {
                    Text(strings.cancel)
                }
            },
        )
    }

    if (pendingDeleteBulk) {
        AlertDialog(
            onDismissRequest = { pendingDeleteBulk = false },
            title = { Text(strings.deleteSelectedTitle) },
            text = { Text(strings.deleteConversationBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMultiple(selectedIds)
                        pendingDeleteBulk = false
                        selectedIds = emptySet()
                        isEditMode = false
                    }
                ) {
                    Text(strings.delete, color = colors.destructive, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteBulk = false }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalIosColors.current
    val bg = when {
        selected && colors.isDark -> colors.accentBlue
        selected -> colors.accentBlue
        else -> colors.searchFieldBg
    }
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) Color.White else colors.label.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SetupBannerCard(
    title: String,
    body: String,
    buttonLabel: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val colors = LocalIosColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.groupedBackground.takeIf { !colors.isDark } ?: colors.cardBackground,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SimCard,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.label)
                Spacer(Modifier.height(2.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = colors.secondaryLabel)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("setup_banner_button"),
                ) {
                    Text(buttonLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedGrid(
    items: List<ConversationItem>,
    isEditMode: Boolean,
    selectedIds: Set<Long>,
    onItemClick: (ConversationItem) -> Unit,
    onItemLongPress: (ConversationItem) -> Unit,
) {
    val colors = LocalIosColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                rowItems.forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .combinedClickable(
                                onClick = { onItemClick(item) },
                                onLongClick = { onItemLongPress(item) },
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box {
                            IosAvatar(
                                name = item.displayName,
                                photoUri = item.photoUri,
                                colorIndex = item.colorIndex,
                                size = 68.dp,
                            )
                            if (isEditMode) {
                                Icon(
                                    imageVector = if (item.threadId in selectedIds) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (item.threadId in selectedIds) colors.accentBlue else Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(22.dp)
                                        .background(colors.background, CircleShape),
                                )
                            } else if (item.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentBlue)
                                        .border(2.dp, colors.background, CircleShape),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = colors.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConversationRowContent(
    item: ConversationItem,
    isEditMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Edit mode selection circle slides in smoothly without reserving blank gutter in normal mode
        AnimatedVisibility(visible = isEditMode) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) colors.accentBlue else colors.tertiaryLabel,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
            }
        }

        // Avatar aligns flush with the 'All' pill / Search / Messages left edge; unread dot tucks cleanly in outer margin
        Box(contentAlignment = Alignment.CenterStart) {
            if (!isEditMode && item.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = (-11).dp)
                        .size(7.5.dp)
                        .clip(CircleShape)
                        .background(colors.accentBlue),
                )
            }
            IosAvatar(
                name = item.displayName,
                photoUri = item.photoUri,
                colorIndex = item.colorIndex,
                size = 50.dp,
            )
        }
        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = if (item.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = colors.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = formatRelativeTimestamp(item.timestamp, strings),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                    color = if (item.unreadCount > 0) colors.accentBlue else colors.secondaryLabel,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.tertiaryLabel,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.draftText.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = colors.accentBlue,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 2.dp),
                    )
                }
                val snippetText = item.draftText.ifBlank { item.snippet.ifBlank { strings.noPreview } }
                val snippetHasRtl = remember(snippetText) {
                    snippetText.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF' }
                }
                Text(
                    text = snippetText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        textDirection = if (snippetHasRtl) {
                            androidx.compose.ui.text.style.TextDirection.Rtl
                        } else {
                            androidx.compose.ui.text.style.TextDirection.Ltr
                        },
                        textAlign = if (snippetHasRtl) TextAlign.Right else TextAlign.Left,
                    ),
                    color = colors.secondaryLabel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (item.isMuted) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.NotificationsOff,
                        contentDescription = strings.mute,
                        tint = colors.secondaryLabel,
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (item.isPinned) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = strings.pinned,
                        tint = colors.accentOrangeOrGray(),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun com.example.ui.theme.IosColors.accentOrangeOrGray(): Color = Color(0xFFFF9500)

private fun toggleSelection(set: Set<Long>, id: Long): Set<Long> =
    if (id in set) set - id else set + id

@Composable
private fun MessageSearchResultRow(
    item: MessageSearchResultItem,
    query: String,
    onClick: () -> Unit,
) {
    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current

    val snippetText = remember(item.body) {
        item.body
            .replace("\r", "")
            .replace('\n', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
    }
    val snippetHasRtl = remember(snippetText) {
        snippetText.any { ch ->
            ch in '\u0600'..'\u06FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
        }
    }
    val highlightedSnippet = remember(snippetText, query, colors.accentBlue) {
        val ranges = findNormalizedMatchRanges(snippetText, query)
        buildAnnotatedString {
            append(snippetText)
            ranges.forEach { range ->
                addStyle(
                    style = SpanStyle(
                        color = colors.accentBlue,
                        fontWeight = FontWeight.SemiBold,
                        background = colors.accentBlue.copy(alpha = 0.14f),
                    ),
                    start = range.first,
                    end = (range.last + 1).coerceAtMost(snippetText.length),
                )
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp)
            .testTag("message_search_result_${item.messageId}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosAvatar(
            name = item.displayName,
            photoUri = item.photoUri,
            colorIndex = item.colorIndex,
            size = 48.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatRelativeTimestamp(item.timestamp, strings),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = colors.secondaryLabel,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.tertiaryLabel,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = highlightedSnippet,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    textDirection = if (snippetHasRtl) TextDirection.Rtl else TextDirection.Ltr,
                    textAlign = if (snippetHasRtl) TextAlign.Right else TextAlign.Left,
                ),
                color = colors.secondaryLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

