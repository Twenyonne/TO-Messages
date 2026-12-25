package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BubbleStyle
import com.example.ui.components.IosAvatar
import com.example.ui.components.IosGroupedSection
import com.example.ui.components.IosInsetDivider
import com.example.ui.components.IosSwitch
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors

@Composable
fun ContactInfoScreen(
    displayName: String,
    address: String,
    photoUri: String?,
    colorIndex: Int,
    isPinned: Boolean,
    isMuted: Boolean,
    globalBubbleStyle: BubbleStyle,
    bubbleStyleOverride: String?,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onSetBubbleOverride: (String?) -> Unit,
    onDeleteThread: () -> Unit,
) {
    BackHandler { onBack() }

    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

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
                    .height(50.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("contact_info_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                        contentDescription = "Back",
                        tint = colors.accentBlue,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
            }

            // Big Centered Avatar & Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IosAvatar(
                    name = displayName,
                    photoUri = photoUri,
                    colorIndex = colorIndex,
                    size = 92.dp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.label,
                    textAlign = TextAlign.Center,
                )
                if (displayName != address) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryLabel,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // iOS Quick Action Tiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.Call,
                    label = strings.call,
                    accent = colors.accentBlue,
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$address")))
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.ContentCopy,
                    label = strings.copy,
                    accent = colors.accentBlue,
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("phone", address))
                        Toast.makeText(context, strings.copied, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.PushPin,
                    label = if (isPinned) strings.unpin else strings.pin,
                    accent = if (isPinned) Color(0xFFFF9500) else colors.accentBlue,
                    onClick = onTogglePin,
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.NotificationsOff,
                    label = strings.mute,
                    accent = if (isMuted) colors.destructive else colors.accentBlue,
                    onClick = onToggleMute,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(22.dp))

            IosGroupedSection {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.hideAlerts,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.label,
                        modifier = Modifier.weight(1f),
                    )
                    IosSwitch(
                        checked = isMuted,
                        onCheckedChange = { onToggleMute() },
                        testTag = "contact_mute_switch",
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            val effectiveStyle = bubbleStyleOverride ?: globalBubbleStyle.key
            IosGroupedSection(header = strings.bubbleStyle) {
                BubbleOptionRow(
                    label = strings.imessageBlue,
                    selected = effectiveStyle == BubbleStyle.IOS_BLUE.key,
                    swatchColor = colors.accentBlue,
                    onClick = { onSetBubbleOverride(BubbleStyle.IOS_BLUE.key) },
                )
                IosInsetDivider()
                BubbleOptionRow(
                    label = strings.classicSmsGreen,
                    selected = effectiveStyle == BubbleStyle.SMS_GREEN.key,
                    swatchColor = colors.accentGreen,
                    onClick = { onSetBubbleOverride(BubbleStyle.SMS_GREEN.key) },
                )
            }

            Spacer(Modifier.height(22.dp))

            IosGroupedSection {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDeleteDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("contact_delete_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = colors.destructive, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.delete,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = colors.destructive,
                    )
                }
            }

            Spacer(Modifier.height(36.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(strings.deleteConversationTitle) },
            text = { Text(strings.deleteConversationBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteThread()
                    }
                ) {
                    Text(strings.delete, color = colors.destructive, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalIosColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BubbleOptionRow(
    label: String,
    selected: Boolean,
    swatchColor: Color,
    onClick: () -> Unit,
) {
    val colors = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(swatchColor),
        )
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accentBlue, modifier = Modifier.size(20.dp))
        }
    }
}
