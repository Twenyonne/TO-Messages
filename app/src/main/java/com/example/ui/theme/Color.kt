package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Authentic iOS palette tokens
val IosBlueLight = Color(0xFF007AFF)
val IosBlueLightTop = Color(0xFF289CFF)
val IosBlueDark = Color(0xFF0A84FF)
val IosBlueDarkTop = Color(0xFF2A9BFF)

val IosGreenLight = Color(0xFF34C759)
val IosGreenLightTop = Color(0xFF53D769)
val IosGreenDark = Color(0xFF30D158)
val IosGreenDarkTop = Color(0xFF4CE06F)

val IosRedLight = Color(0xFFFF3B30)
val IosRedDark = Color(0xFFFF453A)
val IosOrange = Color(0xFFFF9500)
val IosPurple = Color(0xFFAF52DE)
val IosIndigo = Color(0xFF5856D6)
val IosTeal = Color(0xFF5AC8FA)
val IosPink = Color(0xFFFF2D55)

val AvatarPalette = listOf(
    Color(0xFF8E8E93),
    Color(0xFF007AFF),
    Color(0xFF34C759),
    Color(0xFFFF9500),
    Color(0xFFAF52DE),
    Color(0xFF5856D6),
    Color(0xFF5AC8FA),
    Color(0xFFFF2D55),
)

@Immutable
data class IosColors(
    val isDark: Boolean,
    val background: Color,
    val groupedBackground: Color,
    val cardBackground: Color,
    val secondaryCard: Color,
    val barBackground: Color,
    val separator: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val accentBlue: Color,
    val accentBlueTop: Color,
    val accentGreen: Color,
    val accentGreenTop: Color,
    val destructive: Color,
    val incomingBubble: Color,
    val incomingText: Color,
    val searchFieldBg: Color,
    val composerBorder: Color,
    val switchTrackOff: Color,
    val tapbackPillBg: Color,
    val overlayDim: Color,
)

val LightIosColors = IosColors(
    isDark = false,
    background = Color(0xFFFFFFFF),
    groupedBackground = Color(0xFFF2F2F7),
    cardBackground = Color(0xFFFFFFFF),
    secondaryCard = Color(0xFFE5E5EA),
    barBackground = Color(0xEBFAFAFC),
    separator = Color(0xFFD1D1D6),
    label = Color(0xFF000000),
    secondaryLabel = Color(0xFF8E8E93),
    tertiaryLabel = Color(0xFFC7C7CC),
    accentBlue = IosBlueLight,
    accentBlueTop = IosBlueLightTop,
    accentGreen = IosGreenLight,
    accentGreenTop = IosGreenLightTop,
    destructive = IosRedLight,
    incomingBubble = Color(0xFFE9E9EB),
    incomingText = Color(0xFF000000),
    searchFieldBg = Color(0x1F767680),
    composerBorder = Color(0xFFC6C6C8),
    switchTrackOff = Color(0xFFE9E9EA),
    tapbackPillBg = Color(0xFFF8F8FA),
    overlayDim = Color(0x73000000),
)

val DarkIosColors = IosColors(
    isDark = true,
    background = Color(0xFF000000),
    groupedBackground = Color(0xFF000000),
    cardBackground = Color(0xFF1C1C1E),
    secondaryCard = Color(0xFF2C2C2E),
    barBackground = Color(0xEB121214),
    separator = Color(0xFF38383A),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0xFF98989F),
    tertiaryLabel = Color(0xFF48484A),
    accentBlue = IosBlueDark,
    accentBlueTop = IosBlueDarkTop,
    accentGreen = IosGreenDark,
    accentGreenTop = IosGreenDarkTop,
    destructive = IosRedDark,
    incomingBubble = Color(0xFF262629),
    incomingText = Color(0xFFFFFFFF),
    searchFieldBg = Color(0x3D767680),
    composerBorder = Color(0xFF3A3A3C),
    switchTrackOff = Color(0xFF39393D),
    tapbackPillBg = Color(0xFF2C2C2E),
    overlayDim = Color(0xA6000000),
)
