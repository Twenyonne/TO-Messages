package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalIosColors

enum class ChatWallpaper(
    val key: String,
    val labelEn: String,
    val labelFa: String,
    val hasTint: Boolean,
) {
    DEFAULT("default", "Default", "پیش‌فرض", false),
    DOTS("dots", "Dots", "نقطه‌ای", true),
    AURORA("aurora", "Aurora", "شفق", true),
    STARLIGHT("starlight", "Starlight", "ستاره‌باران", true),
    SUNSET("sunset", "Sunset", "غروب", true),
    WAVES("waves", "Waves", "امواج", true),
    PRISM("prism", "Prism", "منشوری", true),
    SAND("sand", "Sand", "شنی", true),
    OCEAN("ocean", "Ocean", "اقیانوس", true),
    SAGE("sage", "Sage", "مریم‌گلی", true),
    LAVENDER("lavender", "Lavender", "اسطوخودوس", true),
    LINEN("linen", "Linen", "کتانی", true);

    companion object {
        fun fromKey(key: String?): ChatWallpaper =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

@Composable
fun ChatWallpaperBackground(
    wallpaperKey: String?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalIosColors.current
    val wallpaper = ChatWallpaper.fromKey(wallpaperKey)
    val isDark = colors.isDark

    Box(modifier = modifier.fillMaxSize()) {
        when (wallpaper) {
            ChatWallpaper.DEFAULT -> {
                Box(Modifier.fillMaxSize().background(colors.background))
            }

            ChatWallpaper.DOTS -> {
                val base = if (isDark) Color(0xFF0A0A0D) else Color(0xFFF6F7F9)
                val dot = if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.055f) else Color(0xFF0F172A).copy(alpha = 0.06f)
                Canvas(Modifier.fillMaxSize().background(base)) {
                    val step = 22.dp.toPx()
                    var y = step / 2f
                    var row = 0
                    while (y < size.height + step) {
                        val xOffset = if (row % 2 == 0) 0f else step / 2f
                        var x = xOffset + step / 2f
                        while (x < size.width + step) {
                            drawCircle(color = dot, radius = 1.4.dp.toPx(), center = Offset(x, y))
                            x += step
                        }
                        y += step
                        row++
                    }
                }
            }

            ChatWallpaper.AURORA -> {
                val bg = if (isDark) Color(0xFF080D14) else Color(0xFFF4F9FB)
                val c1 = if (isDark) Color(0xFF0D4F4F).copy(alpha = 0.36f) else Color(0xFFA7F3D0).copy(alpha = 0.45f)
                val c2 = if (isDark) Color(0xFF1D3B78).copy(alpha = 0.36f) else Color(0xFFBFDBFE).copy(alpha = 0.48f)
                val c3 = if (isDark) Color(0xFF3A1F5D).copy(alpha = 0.25f) else Color(0xFFE0E7FF).copy(alpha = 0.42f)
                Canvas(Modifier.fillMaxSize().background(bg)) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(c1, Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height * 0.18f),
                            radius = size.maxDimension * 0.65f,
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(c2, Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.42f),
                            radius = size.maxDimension * 0.65f,
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(c3, Color.Transparent),
                            center = Offset(size.width * 0.3f, size.height * 0.88f),
                            radius = size.maxDimension * 0.6f,
                        )
                    )
                }
            }

            ChatWallpaper.STARLIGHT -> {
                val top = if (isDark) Color(0xFF070A16) else Color(0xFFEEF2FF)
                val bottom = if (isDark) Color(0xFF0E1328) else Color(0xFFE0E7FF)
                val nebula = if (isDark) Color(0xFF4F46E5).copy(alpha = 0.20f) else Color(0xFF818CF8).copy(alpha = 0.24f)
                val star = if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFF312E81).copy(alpha = 0.13f)
                Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom)))) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(nebula, Color.Transparent),
                            center = Offset(size.width * 0.72f, size.height * 0.28f),
                            radius = size.maxDimension * 0.72f,
                        )
                    )
                    val cols = 5
                    val cellW = size.width / cols
                    val cellH = 44.dp.toPx()
                    var row = 0
                    var y = cellH * 0.5f
                    while (y < size.height) {
                        for (c in 0 until cols) {
                            val hash = ((row * 73856093) xor (c * 19349663)) and 0x7FFFFFFF
                            val sx = c * cellW + ((hash % 80) / 100f + 0.1f) * cellW
                            val sy = y + (((hash / 80) % 70) / 100f - 0.35f) * cellH
                            val radius = if (hash % 5 == 0) 1.7.dp.toPx() else 0.9.dp.toPx()
                            drawCircle(color = star, radius = radius, center = Offset(sx, sy))
                        }
                        y += cellH
                        row++
                    }
                }
            }

            ChatWallpaper.SUNSET -> {
                val top = if (isDark) Color(0xFF1A0F1A) else Color(0xFFFFF3ED)
                val mid = if (isDark) Color(0xFF211219) else Color(0xFFFDE7EA)
                val bottom = if (isDark) Color(0xFF0E0910) else Color(0xFFF9DCE7)
                val glowWarm = if (isDark) Color(0xFFFB7185).copy(alpha = 0.18f) else Color(0xFFFDA4AF).copy(alpha = 0.32f)
                val glowGold = if (isDark) Color(0xFFF59E0B).copy(alpha = 0.13f) else Color(0xFFFCD34D).copy(alpha = 0.25f)
                Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, mid, bottom)))) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glowGold, Color.Transparent),
                            center = Offset(size.width * 0.22f, size.height * 0.22f),
                            radius = size.maxDimension * 0.65f,
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glowWarm, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.72f),
                            radius = size.maxDimension * 0.7f,
                        )
                    )
                }
            }

            ChatWallpaper.WAVES -> {
                val top = if (isDark) Color(0xFF071315) else Color(0xFFECFEFF)
                val bottom = if (isDark) Color(0xFF050B0F) else Color(0xFFE0F2FE)
                val waveColor = if (isDark) Color(0xFF2DD4BF).copy(alpha = 0.08f) else Color(0xFF0284C7).copy(alpha = 0.08f)
                Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom)))) {
                    val waveGap = 42.dp.toPx()
                    val stroke = Stroke(width = 1.1.dp.toPx())
                    var y = waveGap * 0.6f
                    var i = 0
                    while (y < size.height + waveGap) {
                        val amp = (10 + (i % 3) * 4).dp.toPx()
                        val path = Path().apply {
                            moveTo(0f, y)
                            cubicTo(
                                size.width * 0.30f, y - amp,
                                size.width * 0.70f, y + amp,
                                size.width, y - amp * 0.2f,
                            )
                        }
                        drawPath(path = path, color = waveColor, style = stroke)
                        y += waveGap
                        i++
                    }
                }
            }

            ChatWallpaper.PRISM -> {
                val base = if (isDark) Color(0xFF0C0F14) else Color(0xFFF3F6FA)
                val line = if (isDark) Color(0xFF94A3B8).copy(alpha = 0.055f) else Color(0xFF334155).copy(alpha = 0.06f)
                val accentGlow = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.09f) else Color(0xFF7DD3FC).copy(alpha = 0.22f)
                Canvas(Modifier.fillMaxSize().background(base)) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(accentGlow, Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.35f),
                            radius = size.maxDimension * 0.75f,
                        )
                    )
                    val step = 34.dp.toPx()
                    val strokePx = 0.8.dp.toPx()
                    var x = -size.height
                    while (x < size.width + size.height) {
                        drawLine(
                            color = line,
                            start = Offset(x, 0f),
                            end = Offset(x + size.height * 0.65f, size.height),
                            strokeWidth = strokePx,
                        )
                        drawLine(
                            color = line,
                            start = Offset(x + size.height * 0.65f, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = strokePx,
                        )
                        x += step
                    }
                }
            }

            ChatWallpaper.SAND -> {
                val top = if (isDark) Color(0xFF171310) else Color(0xFFFAF5EE)
                val bottom = if (isDark) Color(0xFF0D0B09) else Color(0xFFF0E6D8)
                val dot = if (isDark) Color(0xFFE6D5C3).copy(alpha = 0.035f) else Color(0xFF8B6F4E).copy(alpha = 0.045f)
                Canvas(
                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom)))
                ) {
                    val step = 30.dp.toPx()
                    var y = step / 2f
                    while (y < size.height) {
                        drawCircle(color = dot, radius = 9.dp.toPx(), center = Offset(size.width * 0.18f, y))
                        drawCircle(color = dot, radius = 12.dp.toPx(), center = Offset(size.width * 0.84f, y + step * 0.5f))
                        y += step * 3.2f
                    }
                }
            }

            ChatWallpaper.OCEAN -> {
                val top = if (isDark) Color(0xFF08121E) else Color(0xFFEDF6FD)
                val mid = if (isDark) Color(0xFF0A1B2E) else Color(0xFFE2F0FA)
                val bottom = if (isDark) Color(0xFF060E18) else Color(0xFFD6E8F7)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(
                            colors = listOf(top, mid, bottom),
                            start = Offset.Zero,
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                        )
                    )
                )
            }

            ChatWallpaper.SAGE -> {
                val top = if (isDark) Color(0xFF0B1410) else Color(0xFFF1F7F2)
                val bottom = if (isDark) Color(0xFF070E0B) else Color(0xFFE2EDE4)
                val glow = if (isDark) Color(0xFF34D399).copy(alpha = 0.07f) else Color(0xFF86EFAC).copy(alpha = 0.20f)
                Canvas(
                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom)))
                ) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glow, Color.Transparent),
                            center = Offset(size.width * 0.8f, size.height * 0.2f),
                            radius = size.maxDimension * 0.7f,
                        )
                    )
                }
            }

            ChatWallpaper.LAVENDER -> {
                val top = if (isDark) Color(0xFF130E1C) else Color(0xFFF5F2FB)
                val bottom = if (isDark) Color(0xFF0A0810) else Color(0xFFE9E2F5)
                val glow = if (isDark) Color(0xFFA78BFA).copy(alpha = 0.11f) else Color(0xFFC4B5FD).copy(alpha = 0.26f)
                Canvas(
                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom)))
                ) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glow, Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.3f),
                            radius = size.maxDimension * 0.75f,
                        )
                    )
                }
            }

            ChatWallpaper.LINEN -> {
                val base = if (isDark) Color(0xFF101012) else Color(0xFFF8F6F2)
                val line = if (isDark) Color.White.copy(alpha = 0.032f) else Color(0xFF475569).copy(alpha = 0.045f)
                Canvas(Modifier.fillMaxSize().background(base)) {
                    val gap = 14.dp.toPx()
                    var x = -size.height
                    while (x < size.width + size.height) {
                        drawLine(
                            color = line,
                            start = Offset(x, 0f),
                            end = Offset(x + size.height, size.height),
                            strokeWidth = 0.8.dp.toPx(),
                        )
                        x += gap
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBackgroundPickerRow(
    selectedKey: String?,
    outgoingBubbleColor: Color,
    language: AppLanguage,
    onSelect: (String) -> Unit,
    incomingBubbleColor: Color? = null,
    tagPrefix: String = "wallpaper",
) {
    val colors = LocalIosColors.current
    val currentWallpaper = ChatWallpaper.fromKey(selectedKey)
    val resolvedIncomingPreview = incomingBubbleColor ?: colors.incomingBubble.copy(alpha = 0.92f)

    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(ChatWallpaper.entries, key = { it.key }) { wp ->
            val isSelected = currentWallpaper == wp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(wp.key) }
                    .testTag("${tagPrefix}_${wp.key}"),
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
                                .background(resolvedIncomingPreview),
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.End)
                                .size(width = 34.dp, height = 10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(outgoingBubbleColor),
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
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) colors.accentBlue else colors.secondaryLabel,
                )
            }
        }
    }
}
