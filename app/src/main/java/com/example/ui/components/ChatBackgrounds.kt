package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
