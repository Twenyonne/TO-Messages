package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.LocalIosColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Authentic iOS speech bubble shape with optional curved bottom corner tail.
 * Mirrors automatically in RTL layouts (Persian).
 */
class IosBubbleShape(
    private val isOutgoing: Boolean,
    private val showTail: Boolean,
    private val cornerRadiusDp: Dp = 18.dp,
    private val tailWidthDp: Dp = 7.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val r = with(density) { cornerRadiusDp.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2f)
        // Always reserve tail margin so tail and non-tail bubbles align on one exact vertical edge (iOS Messages behavior)
        val tw = with(density) { tailWidthDp.toPx() }
        val effectiveIsRight = if (layoutDirection == LayoutDirection.Rtl) !isOutgoing else isOutgoing

        val path = Path().apply {
            if (effectiveIsRight) {
                val right = size.width - tw
                val h = size.height
                moveTo(r, 0f)
                lineTo(right - r, 0f)
                quadraticTo(right, 0f, right, r)
                if (showTail) {
                    lineTo(right, h - r * 0.85f)
                    quadraticTo(right, h - 2f, size.width, h)
                    quadraticTo(right - tw * 0.7f, h, right - tw * 1.45f, h - tw * 0.35f)
                    quadraticTo(right - tw * 2.1f, h, right - r, h)
                } else {
                    lineTo(right, h - r)
                    quadraticTo(right, h, right - r, h)
                }
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
                close()
            } else {
                val left = tw
                val w = size.width
                val h = size.height
                moveTo(left + r, 0f)
                lineTo(w - r, 0f)
                quadraticTo(w, 0f, w, r)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(left + r, h)
                if (showTail) {
                    quadraticTo(left + tw * 2.1f, h, left + tw * 1.45f, h - tw * 0.35f)
                    quadraticTo(left + tw * 0.7f, h, 0f, h)
                    quadraticTo(left, h - 2f, left, h - r * 0.85f)
                } else {
                    quadraticTo(left, h, left, h - r)
                }
                lineTo(left, r)
                quadraticTo(left, 0f, left + r, 0f)
                close()
            }
        }
        return Outline.Generic(path)
    }
}

@Composable
fun IosAvatar(
    name: String,
    photoUri: String?,
    colorIndex: Int,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val baseColor = AvatarPalette[colorIndex.mod(AvatarPalette.size)]
    val topColor = baseColor.copy(alpha = 0.78f)
    val initials = remember(name) {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.isEmpty() -> ""
            parts.first().first().isDigit() || parts.first().startsWith("+") -> ""
            parts.size == 1 -> parts.first().take(1).uppercase()
            else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topColor, baseColor))),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (initials.isNotEmpty()) {
            Text(
                text = initials,
                color = Color.White,
                fontSize = (size.value * 0.38f).sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = name,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}

@Composable
fun IosSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalIosColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.searchFieldBg)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = placeholder,
            tint = colors.secondaryLabel,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = colors.secondaryLabel,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    color = colors.label,
                ),
                cursorBrush = SolidColor(colors.accentBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onQueryChange("") },
                    )
                    .testTag("clear_search_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "Clear",
                    tint = colors.secondaryLabel,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "ios_switch",
) {
    val colors = LocalIosColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accentGreen else colors.switchTrackOff,
        label = "switch_track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switch_thumb",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(51.dp)
                .height(31.dp)
                .clip(CircleShape)
                .background(trackColor),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(27.dp)
                    .shadow(elevation = 2.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

@Composable
fun IosGroupedSection(
    header: String? = null,
    footer: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalIosColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (!header.isNullOrBlank()) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.secondaryLabel,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 6.dp),
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(14.dp),
            color = colors.cardBackground,
            tonalElevation = 0.dp,
        ) {
            Column(content = content)
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = colors.secondaryLabel,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
fun IosInsetDivider(startPadding: Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startPadding),
        thickness = 0.5.dp,
        color = LocalIosColors.current.separator.copy(alpha = 0.65f),
    )
}

@Composable
fun TapbackBadge(
    emoji: String,
    isOutgoing: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalIosColors.current
    val bgColor = if (isOutgoing) colors.cardBackground else colors.accentBlue
    val popScale = androidx.compose.runtime.remember(emoji) { androidx.compose.animation.core.Animatable(0.45f) }
    androidx.compose.runtime.LaunchedEffect(emoji) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.spring(
                dampingRatio = 0.50f,
                stiffness = androidx.compose.animation.core.Spring.StiffnessMedium,
            ),
        )
    }
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .shadow(elevation = 2.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 1.5.dp, color = colors.background, shape = CircleShape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = emoji,
            fontSize = 13.sp,
            color = if (isOutgoing) colors.label else Color.White,
        )
    }
}

fun formatRelativeTimestamp(timestamp: Long, strings: AppStrings): String {
    if (timestamp <= 0L) return ""
    val now = Calendar.getInstance()
    val msg = Calendar.getInstance().apply { timeInMillis = timestamp }
    val diffMs = now.timeInMillis - timestamp

    return when {
        diffMs < 60_000L -> strings.now
        now.get(Calendar.YEAR) == msg.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == msg.get(Calendar.DAY_OF_YEAR) ->
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        now.get(Calendar.YEAR) == msg.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) - msg.get(Calendar.DAY_OF_YEAR) == 1 ->
            strings.yesterday
        diffMs < 6 * 86_400_000L ->
            SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestamp))
        else ->
            SimpleDateFormat("d/M/yy", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatChatHeaderDate(timestamp: Long, strings: AppStrings): String {
    val now = Calendar.getInstance()
    val msg = Calendar.getInstance().apply { timeInMillis = timestamp }
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    return when {
        now.get(Calendar.YEAR) == msg.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == msg.get(Calendar.DAY_OF_YEAR) ->
            "${strings.today} $timeStr"
        now.get(Calendar.YEAR) == msg.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) - msg.get(Calendar.DAY_OF_YEAR) == 1 ->
            "${strings.yesterday} $timeStr"
        else ->
            "${SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(timestamp))} $timeStr"
    }
}

fun formatShortTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
