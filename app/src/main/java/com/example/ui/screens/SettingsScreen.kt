package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOff
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AppPreferences
import com.example.data.BubbleStyle
import com.example.data.IncomingBubbleStyle
import com.example.data.ReceiveChime
import com.example.ui.components.ChatBackgroundPickerRow
import com.example.ui.components.IncomingBubbleSwatchRow
import com.example.ui.components.IosGroupedSection
import com.example.ui.components.IosInsetDivider
import com.example.ui.components.IosSwitch
import com.example.ui.components.OutgoingBubbleSwatchRow
import com.example.ui.components.resolveIncomingColors
import com.example.ui.components.resolveOutgoingAccent
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import com.example.update.UpdateCheckResult
import com.example.update.UpdateChecker
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    isDefaultSmsApp: Boolean,
    onRequestDefaultSms: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onBubbleStyleChange: (BubbleStyle) -> Unit,
    onIncomingBubbleStyleChange: (IncomingBubbleStyle) -> Unit = {},
    onSoundsEnabledChange: (Boolean) -> Unit,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onReceiveChimeChange: (ReceiveChime) -> Unit,
    onCustomSendSoundPicked: (String?) -> Unit,
    onCustomReceiveSoundPicked: (String?) -> Unit,
    onPreviewSendSound: () -> Unit,
    onPreviewReceiveSound: () -> Unit,
    onResetCustomSounds: () -> Unit,
    onDeliveryReportsChange: (Boolean) -> Unit,
    onSendReactionsAsSmsChange: (Boolean) -> Unit,
    onIncludeReplyQuoteSmsChange: (Boolean) -> Unit,
    onLiteBlurChange: (Boolean) -> Unit = {},
    onDefaultChatBackgroundChange: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isCheckingUpdates by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val sendAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            onCustomSendSoundPicked(uri.toString())
        }
    }

    val receiveAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            onCustomReceiveSoundPicked(uri.toString())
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
                .align(Alignment.TopCenter),
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.barBackground)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                            contentDescription = "Back",
                            tint = colors.accentBlue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = strings.settings,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.label,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(48.dp))
                }
                HorizontalDivider(thickness = 0.5.dp, color = colors.separator)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(vertical = 18.dp),
            ) {
                // Default SMS Role Section
                IosGroupedSection(header = strings.smsRoleSection) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isDefaultSmsApp) { onRequestDefaultSms() }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_default_sms_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(
                            icon = Icons.Rounded.SimCard,
                            bg = if (isDefaultSmsApp) colors.accentGreen else colors.accentBlue,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isDefaultSmsApp) strings.defaultSmsActive else strings.defaultSmsBannerTitle,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                color = colors.label,
                            )
                            if (!isDefaultSmsApp) {
                                Text(
                                    text = strings.setAsDefault,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.accentBlue,
                                )
                            }
                        }
                        if (isDefaultSmsApp) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accentGreen)
                        }
                    }
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.Check, bg = colors.accentGreen)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.deliveryReports,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.label,
                            )
                            Text(
                                text = strings.deliveryReportsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IosSwitch(
                            checked = preferences.deliveryReportsEnabled,
                            onCheckedChange = onDeliveryReportsChange,
                            testTag = "delivery_reports_switch",
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Smart SMS Reactions & Replies Section (both default ON)
                IosGroupedSection(header = strings.smartSmsSection) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.AutoAwesome, bg = Color(0xFFFF375F))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.sendReactionsAsSms,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.label,
                            )
                            Text(
                                text = strings.sendReactionsAsSmsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IosSwitch(
                            checked = preferences.sendReactionsAsSms,
                            onCheckedChange = onSendReactionsAsSmsChange,
                            testTag = "send_reactions_sms_switch",
                        )
                    }
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.ChatBubbleOutline, bg = Color(0xFF007AFF))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.includeReplyQuoteSms,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.label,
                            )
                            Text(
                                text = strings.includeReplyQuoteSmsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IosSwitch(
                            checked = preferences.includeReplyQuoteSms,
                            onCheckedChange = onIncludeReplyQuoteSmsChange,
                            testTag = "include_reply_quote_switch",
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Language & Appearance Section
                IosGroupedSection(header = strings.appearanceSection) {
                    // Language Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.Language, bg = Color(0xFF5856D6))
                        Spacer(Modifier.width(12.dp))
                        Text(strings.language, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
                        SegmentedMiniToggle(
                            options = listOf("English" to (preferences.language == AppLanguage.ENGLISH), "فارسی" to (preferences.language == AppLanguage.PERSIAN)),
                            onSelect = { index ->
                                onLanguageChange(if (index == 0) AppLanguage.ENGLISH else AppLanguage.PERSIAN)
                            },
                            tagPrefix = "lang",
                        )
                    }
                    IosInsetDivider(startPadding = 58.dp)

                    // Theme Mode Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.DarkMode, bg = Color(0xFF1C1C1E))
                        Spacer(Modifier.width(12.dp))
                        Text(strings.appearance, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 58.dp, end = 16.dp, bottom = 12.dp),
                    ) {
                        SegmentedMiniToggle(
                            options = listOf(
                                strings.themeSystem to (preferences.themeMode == AppThemeMode.SYSTEM),
                                strings.themeLight to (preferences.themeMode == AppThemeMode.LIGHT),
                                strings.themeDark to (preferences.themeMode == AppThemeMode.DARK),
                            ),
                            onSelect = { index ->
                                val mode = when (index) {
                                    0 -> AppThemeMode.SYSTEM
                                    1 -> AppThemeMode.LIGHT
                                    else -> AppThemeMode.DARK
                                }
                                onThemeModeChange(mode)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tagPrefix = "theme",
                        )
                    }
                    IosInsetDivider(startPadding = 58.dp)

                    // Bubble Colors (My Messages + Incoming Messages)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.ChatBubbleOutline, bg = resolveOutgoingAccent(preferences.bubbleStyle, colors))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = strings.myBubbleColor,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.label,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutgoingBubbleSwatchRow(
                        selectedStyle = preferences.bubbleStyle,
                        language = language,
                        onSelect = onBubbleStyleChange,
                        tagPrefix = "global_outgoing",
                    )
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.ChatBubbleOutline, bg = Color(0xFF6366F1))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = strings.incomingBubbleColor,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.label,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    IncomingBubbleSwatchRow(
                        selectedStyle = preferences.incomingBubbleStyle,
                        language = language,
                        onSelect = onIncomingBubbleStyleChange,
                        tagPrefix = "global_incoming",
                    )
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.Wallpaper, bg = Color(0xFF30B0C7))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.chatBackground,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.label,
                            )
                            Text(
                                text = strings.globalChatBackgroundHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                            )
                        }
                    }
                    ChatBackgroundPickerRow(
                        selectedKey = preferences.defaultChatBackgroundKey,
                        outgoingBubbleColor = resolveOutgoingAccent(preferences.bubbleStyle, colors),
                        incomingBubbleColor = resolveIncomingColors(preferences.incomingBubbleStyle, colors).first,
                        language = language,
                        onSelect = onDefaultChatBackgroundChange,
                        tagPrefix = "global_wallpaper",
                    )
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.BlurOff, bg = Color(0xFF8E8E93))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.liteGlassMode,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.label,
                            )
                            Text(
                                text = strings.liteGlassHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IosSwitch(
                            checked = preferences.liteBlurEnabled,
                            onCheckedChange = onLiteBlurChange,
                            testTag = "lite_glass_switch",
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Sounds & Haptics Section
                IosGroupedSection(
                    header = strings.soundsAndHaptics,
                    footer = strings.personalNoteFooter,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.VolumeUp, bg = Color(0xFFFF2D55))
                        Spacer(Modifier.width(12.dp))
                        Text(strings.messageSounds, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
                        IosSwitch(
                            checked = preferences.soundsEnabled,
                            onCheckedChange = onSoundsEnabledChange,
                            testTag = "sounds_switch",
                        )
                    }
                    IosInsetDivider(startPadding = 58.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.Vibration, bg = Color(0xFFFF9500))
                        Spacer(Modifier.width(12.dp))
                        Text(strings.haptics, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
                        IosSwitch(
                            checked = preferences.hapticsEnabled,
                            onCheckedChange = onHapticsEnabledChange,
                            testTag = "haptics_switch",
                        )
                    }
                    IosInsetDivider(startPadding = 58.dp)

                    // Chime options (tap to select + preview!)
                    ChimeRow(
                        label = strings.chimeTriTone,
                        selected = preferences.receiveChime == ReceiveChime.TRI_TONE && preferences.customReceiveSoundUri == null,
                        onClick = { onReceiveChimeChange(ReceiveChime.TRI_TONE) },
                    )
                    IosInsetDivider(startPadding = 58.dp)
                    ChimeRow(
                        label = strings.chimeCrystalNote,
                        selected = preferences.receiveChime == ReceiveChime.CRYSTAL_NOTE && preferences.customReceiveSoundUri == null,
                        onClick = { onReceiveChimeChange(ReceiveChime.CRYSTAL_NOTE) },
                    )
                    IosInsetDivider(startPadding = 58.dp)
                    ChimeRow(
                        label = strings.chimeAurora,
                        selected = preferences.receiveChime == ReceiveChime.AURORA && preferences.customReceiveSoundUri == null,
                        onClick = { onReceiveChimeChange(ReceiveChime.AURORA) },
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Custom Personal Audio Files Section
                IosGroupedSection(header = strings.customAudioHeader) {
                    CustomAudioRow(
                        label = strings.customSendSound,
                        isCustomActive = preferences.customSendSoundUri != null,
                        activeText = strings.customActive,
                        builtInText = strings.usingBuiltIn,
                        onClick = { sendAudioPicker.launch(arrayOf("audio/*")) },
                        onPreview = onPreviewSendSound,
                        testTag = "pick_send_sound",
                    )
                    IosInsetDivider(startPadding = 58.dp)
                    CustomAudioRow(
                        label = strings.customReceiveSound,
                        isCustomActive = preferences.customReceiveSoundUri != null,
                        activeText = strings.customActive,
                        builtInText = strings.usingBuiltIn,
                        onClick = { receiveAudioPicker.launch(arrayOf("audio/*")) },
                        onPreview = onPreviewReceiveSound,
                        testTag = "pick_receive_sound",
                    )
                    if (preferences.customSendSoundUri != null || preferences.customReceiveSoundUri != null) {
                        IosInsetDivider(startPadding = 58.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onResetCustomSounds() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingsBadgeIcon(icon = Icons.Rounded.Refresh, bg = colors.secondaryLabel)
                            Spacer(Modifier.width(12.dp))
                            Text(strings.resetSounds, style = MaterialTheme.typography.bodyLarge, color = colors.accentBlue)
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                IosGroupedSection(header = strings.aboutSection) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            strings.appName,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.label,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "${strings.versionLabel} ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryLabel,
                        )
                    }
                    if (BuildConfig.ENABLE_GITHUB_UPDATER) {
                        IosInsetDivider(startPadding = 58.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isCheckingUpdates) {
                                    isCheckingUpdates = true
                                    scope.launch {
                                        updateResult = UpdateChecker.checkLatest(BuildConfig.VERSION_NAME)
                                        isCheckingUpdates = false
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 13.dp)
                                .testTag("settings_check_updates_row"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingsBadgeIcon(icon = Icons.Rounded.SystemUpdate, bg = colors.accentBlue)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (isCheckingUpdates) strings.checkingUpdates else strings.checkForUpdates,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.label,
                                modifier = Modifier.weight(1f),
                            )
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(
                                    color = colors.accentBlue,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.tertiaryLabel,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPrivacyDialog = true }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                            .testTag("settings_privacy_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.PrivacyTip, bg = Color(0xFF34C759))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = strings.privacyPolicy,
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
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:arsin.2123.44@gmail.com")).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                } catch (_: Exception) {
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                            .testTag("settings_support_email_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.Email, bg = Color(0xFF5856D6))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = strings.supportEmailLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.label,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "arsin.2123.44@gmail.com",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryLabel,
                        )
                    }
                    IosInsetDivider(startPadding = 58.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val tgIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("tg://resolve?domain=Espierz"),
                                ).apply {
                                    addCategory(Intent.CATEGORY_BROWSABLE)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                val opened = try {
                                    if (tgIntent.resolveActivity(context.packageManager) != null) {
                                        context.startActivity(tgIntent)
                                        true
                                    } else false
                                } catch (_: Exception) {
                                    false
                                }
                                if (!opened) {
                                    try {
                                        val webIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://t.me/Espierz"),
                                        ).apply {
                                            addCategory(Intent.CATEGORY_BROWSABLE)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(webIntent)
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                            .testTag("settings_developer_row"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsBadgeIcon(icon = Icons.Rounded.Person, bg = Color(0xFF0088CC))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = strings.developerLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.label,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = strings.developerHandle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.accentBlue,
                        )
                        Spacer(Modifier.width(4.dp))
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

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = colors.cardBackground,
            title = { Text(strings.privacyPolicy, color = colors.label) },
            text = {
                Text(
                    text = strings.privacyPolicyBody,
                    color = colors.secondaryLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(strings.done, color = colors.accentBlue, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    val activeUpdateResult = if (BuildConfig.ENABLE_GITHUB_UPDATER) updateResult else null
    if (activeUpdateResult != null) {
        when (activeUpdateResult) {
            is UpdateCheckResult.UpdateAvailable -> {
                AlertDialog(
                    onDismissRequest = { updateResult = null },
                    containerColor = colors.cardBackground,
                    title = {
                        Text(
                            text = "${strings.updateAvailableTitle} (${activeUpdateResult.latestVersion})",
                            color = colors.label,
                        )
                    },
                    text = {
                        Text(
                            text = activeUpdateResult.releaseNotes.ifBlank {
                                "${strings.versionLabel} ${activeUpdateResult.latestVersion}"
                            },
                            color = colors.secondaryLabel,
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val url = activeUpdateResult.releaseUrl
                                updateResult = null
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (_: Exception) {
                                }
                            }
                        ) {
                            Text(strings.viewRelease, color = colors.accentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { updateResult = null }) {
                            Text(strings.cancel, color = colors.secondaryLabel)
                        }
                    },
                )
            }
            is UpdateCheckResult.UpToDate -> {
                AlertDialog(
                    onDismissRequest = { updateResult = null },
                    containerColor = colors.cardBackground,
                    title = { Text(strings.upToDateTitle, color = colors.label) },
                    text = {
                        Text(
                            "${strings.upToDateBody}\n${strings.versionLabel} ${activeUpdateResult.currentVersion}",
                            color = colors.secondaryLabel,
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { updateResult = null }) {
                            Text(strings.done, color = colors.accentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    },
                )
            }
            is UpdateCheckResult.Error -> {
                AlertDialog(
                    onDismissRequest = { updateResult = null },
                    containerColor = colors.cardBackground,
                    title = { Text(strings.checkForUpdates, color = colors.label) },
                    text = { Text(strings.updateErrorBody, color = colors.secondaryLabel) },
                    confirmButton = {
                        TextButton(onClick = { updateResult = null }) {
                            Text(strings.done, color = colors.accentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SettingsBadgeIcon(icon: ImageVector, bg: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ChimeRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsBadgeIcon(icon = Icons.Rounded.NotificationsActive, bg = Color(0xFF007AFF))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.label, modifier = Modifier.weight(1f))
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accentBlue, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun CustomAudioRow(
    label: String,
    isCustomActive: Boolean,
    activeText: String,
    builtInText: String,
    onClick: () -> Unit,
    onPreview: () -> Unit,
    testTag: String,
) {
    val colors = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsBadgeIcon(icon = Icons.Rounded.AudioFile, bg = Color(0xFF34C759))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.label)
            Text(
                text = if (isCustomActive) activeText else builtInText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isCustomActive) colors.accentGreen else colors.secondaryLabel,
            )
        }
        IconButton(onClick = onPreview) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = "Preview",
                tint = colors.accentBlue,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SegmentedMiniToggle(
    options: List<Pair<String, Boolean>>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "seg",
) {
    val colors = LocalIosColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(colors.searchFieldBg)
            .padding(2.dp),
    ) {
        options.forEachIndexed { index, (label, selected) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (selected) colors.cardBackground else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("${tagPrefix}_$index"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (selected) colors.label else colors.secondaryLabel,
                    maxLines = 1,
                )
            }
        }
    }
}
