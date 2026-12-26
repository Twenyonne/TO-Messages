package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BubbleStyle
import com.example.data.IncomingBubbleStyle
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.IosColors
import com.example.ui.theme.LocalIosColors

fun resolveOutgoingBrush(style: BubbleStyle, colors: IosColors): Brush {
    val pair = when (style) {
        BubbleStyle.IOS_BLUE -> colors.accentBlueTop to colors.accentBlue
        BubbleStyle.SMS_GREEN -> colors.accentGreenTop to colors.accentGreen
        BubbleStyle.ROYAL_PURPLE -> Color(0xFF9B6BFF) to Color(0xFF635BFF)
        BubbleStyle.SUNSET_CORAL -> Color(0xFFFF5E7E) to Color(0xFFFF3B30)
        BubbleStyle.TEAL_OCEAN -> Color(0xFF14B8A6) to Color(0xFF0284C7)
        BubbleStyle.AMBER_GOLD -> Color(0xFFF59E0B) to Color(0xFFD97706)
    }
    return Brush.verticalGradient(listOf(pair.first, pair.second))
}

fun resolveOutgoingAccent(style: BubbleStyle, colors: IosColors): Color = when (style) {
    BubbleStyle.IOS_BLUE -> colors.accentBlue
    BubbleStyle.SMS_GREEN -> colors.accentGreen
    BubbleStyle.ROYAL_PURPLE -> Color(0xFF7C3AED)
    BubbleStyle.SUNSET_CORAL -> Color(0xFFFF375F)
    BubbleStyle.TEAL_OCEAN -> Color(0xFF0D9488)
    BubbleStyle.AMBER_GOLD -> Color(0xFFD97706)
}

fun resolveIncomingColors(style: IncomingBubbleStyle, colors: IosColors): Pair<Color, Color> {
    val isDark = colors.isDark
    return when (style) {
        IncomingBubbleStyle.DEFAULT -> colors.incomingBubble to colors.incomingText
        IncomingBubbleStyle.SLATE_MIST -> if (isDark) Color(0xFF1E2D40) to Color(0xFFF1F5F9) else Color(0xFFE3EEF9) to Color(0xFF0F172A)
        IncomingBubbleStyle.WARM_SAND -> if (isDark) Color(0xFF2D251E) to Color(0xFFFAF3EB) else Color(0xFFF4EAE0) to Color(0xFF1C1917)
        IncomingBubbleStyle.SOFT_PLUM -> if (isDark) Color(0xFF291F36) to Color(0xFFF5EEFF) else Color(0xFFEFE5FC) to Color(0xFF1E1B2E)
        IncomingBubbleStyle.SAGE_MINT -> if (isDark) Color(0xFF1B2C24) to Color(0xFFECFDF5) else Color(0xFFE2F3EA) to Color(0xFF064E3B)
    }
}

@Composable
fun OutgoingBubbleSwatchRow(
    selectedStyle: BubbleStyle,
    language: AppLanguage,
    onSelect: (BubbleStyle) -> Unit,
    tagPrefix: String = "outgoing_swatch",
) {
    val colors = LocalIosColors.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(BubbleStyle.entries, key = { it.key }) { style ->
            val isSelected = selectedStyle == style
            val brush = resolveOutgoingBrush(style, colors)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(style) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("${tagPrefix}_${style.key}"),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(brush)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) colors.label else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = if (language == AppLanguage.PERSIAN) style.labelFa else style.labelEn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) colors.accentBlue else colors.secondaryLabel,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun IncomingBubbleSwatchRow(
    selectedStyle: IncomingBubbleStyle,
    language: AppLanguage,
    onSelect: (IncomingBubbleStyle) -> Unit,
    tagPrefix: String = "incoming_swatch",
) {
    val colors = LocalIosColors.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(IncomingBubbleStyle.entries, key = { it.key }) { style ->
            val isSelected = selectedStyle == style
            val (bg, textTint) = resolveIncomingColors(style, colors)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(style) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("${tagPrefix}_${style.key}"),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) colors.accentBlue else colors.separator,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = textTint,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = if (language == AppLanguage.PERSIAN) style.labelFa else style.labelEn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) colors.accentBlue else colors.secondaryLabel,
                    maxLines = 1,
                )
            }
        }
    }
}
