package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.ui.components.ChatWallpaper
import com.example.ui.components.ChatWallpaperBackground
import com.example.ui.components.IosAvatar
import com.example.ui.components.IosGroupedSection
import com.example.ui.components.IosInsetDivider
import com.example.ui.components.IosSwitch
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import com.example.ui.theme.LocalAppLanguage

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
    hasCustomAvatar: Boolean = false,
    hasCustomName: Boolean = false,
    chatBackgroundKey: String? = null,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onSetBubbleOverride: (String?) -> Unit,
    onSetCustomAvatar: (Uri?) -> Unit,
    onSetCustomName: (String?) -> Unit,
    onSetChatBackground: (String?) -> Unit,
    onDeleteThread: () -> Unit,
) {
    BackHandler { onBack() }

    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var nicknameInput by remember(displayName) { mutableStateOf(displayName) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onSetCustomAvatar(uri)
        }
    }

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

            // Big Centered Editable Avatar & Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("contact_avatar_picker"),
                ) {
                    IosAvatar(
                        name = displayName,
                        photoUri = photoUri,
                        colorIndex = colorIndex,
                        size = 94.dp,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.accentBlue)
                            .border(2.dp, colors.groupedBackground, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = strings.changePhoto,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.changePhoto,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentBlue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    if (hasCustomAvatar) {
                        Text(
                            text = strings.removePhoto,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.destructive,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSetCustomAvatar(null) }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            nicknameInput = displayName
                            showNameDialog = true
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.label,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.customNickname,
                        tint = colors.accentBlue,
                        modifier = Modifier.size(17.dp),
                    )
                }
                if (displayName != address) {
                    Spacer(Modifier.height(2.dp))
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

            Spacer(Modifier.height(20.dp))

            // Minimal Per-Contact Chat Background Picker
            val currentWallpaper = ChatWallpaper.fromKey(chatBackgroundKey)
            IosGroupedSection(header = strings.chatBackground) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(ChatWallpaper.entries, key = { it.key }) { wp ->
                        val isSelected = currentWallpaper == wp
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { onSetChatBackground(wp.key) }
                                .testTag("wallpaper_${wp.key}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 68.dp, height = 96.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) colors.accentBlue else colors.separator,
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                            ) {
                                ChatWallpaperBackground(wallpaperKey = wp.key)
                                // Miniature chat bubble preview
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.Bottom,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 30.dp, height = 10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(colors.incomingBubble.copy(alpha = 0.92f)),
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .size(width = 34.dp, height = 10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(
                                                if (effectiveStyle == BubbleStyle.SMS_GREEN.key) colors.accentGreen
                                                else colors.accentBlue
                                            ),
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentBlue),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (language == AppLanguage.PERSIAN) wp.labelFa else wp.labelEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) colors.accentBlue else colors.secondaryLabel,
                                maxLines = 1,
                            )
                        }
                    }
                }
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

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(strings.customNickname) },
            text = {
                OutlinedTextField(
                    value = nicknameInput,
                    onValueChange = { nicknameInput = it },
                    placeholder = { Text(strings.customNicknameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetCustomName(nicknameInput.trim().takeIf { it.isNotEmpty() })
                        showNameDialog = false
                    }
                ) {
                    Text(strings.save, color = colors.accentBlue, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Row {
                    if (hasCustomName) {
                        TextButton(
                            onClick = {
                                onSetCustomName(null)
                                showNameDialog = false
                            }
                        ) {
                            Text(strings.resetName, color = colors.destructive)
                        }
                    }
                    TextButton(onClick = { showNameDialog = false }) {
                        Text(strings.cancel)
                    }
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
