package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sms.ConversationItem
import com.example.ui.components.IosGroupedSection
import com.example.ui.components.IosInsetDivider
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import com.example.ui.viewmodel.ConversationFilter

@Composable
fun FiltersScreen(
    conversations: List<ConversationItem>,
    onSelectFilter: (ConversationFilter) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current

    val allCount = conversations.size
    val knownCount = conversations.count { it.isKnownContact }
    val unknownCount = conversations.count { !it.isKnownContact }
    val unreadCount = conversations.count { it.unreadCount > 0 }
    val pinnedCount = conversations.count { it.isPinned }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.messages,
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.label,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("filters_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.settings,
                        tint = colors.accentBlue,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            IosGroupedSection {
                FilterCategoryRow(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    label = strings.allMessagesLabel,
                    count = allCount,
                    onClick = { onSelectFilter(ConversationFilter.ALL) },
                    testTag = "filters_all",
                )
                IosInsetDivider(startPadding = 52.dp)
                FilterCategoryRow(
                    icon = Icons.Rounded.PersonOutline,
                    label = strings.knownSendersLabel,
                    count = knownCount,
                    onClick = { onSelectFilter(ConversationFilter.KNOWN) },
                    testTag = "filters_known",
                )
                IosInsetDivider(startPadding = 52.dp)
                FilterCategoryRow(
                    icon = Icons.Rounded.PersonSearch,
                    label = strings.unknownSendersLabel,
                    count = unknownCount,
                    onClick = { onSelectFilter(ConversationFilter.UNKNOWN) },
                    testTag = "filters_unknown",
                )
                IosInsetDivider(startPadding = 52.dp)
                FilterCategoryRow(
                    icon = Icons.Rounded.MarkChatUnread,
                    label = strings.unreadMessagesLabel,
                    count = unreadCount,
                    onClick = { onSelectFilter(ConversationFilter.UNREAD) },
                    testTag = "filters_unread",
                )
                IosInsetDivider(startPadding = 52.dp)
                FilterCategoryRow(
                    icon = Icons.Rounded.PushPin,
                    label = strings.pinned,
                    count = pinnedCount,
                    onClick = { onSelectFilter(ConversationFilter.PINNED) },
                    testTag = "filters_pinned",
                )
            }

            Spacer(Modifier.height(22.dp))

            IosGroupedSection {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSettings() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = colors.accentBlue,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = strings.settings,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.label,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.tertiaryLabel,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterCategoryRow(
    icon: ImageVector,
    label: String,
    count: Int,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accentBlue,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = colors.label,
            modifier = Modifier.weight(1f),
        )
        if (count > 0) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                color = colors.secondaryLabel,
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.tertiaryLabel,
            modifier = Modifier.size(20.dp),
        )
    }
}
