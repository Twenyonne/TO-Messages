package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ReactionScenario {
    HEARTS,
    CELEBRATION,
    FIRE,
    LAUGH,
    PRAISE,
    SADNESS,
    SHOCK,
    NEGATIVE,
    EMOJI_BURST,
}

private fun scenarioForEmoji(emoji: String): ReactionScenario = when (emoji) {
    "❤️", "❤", "❤️‍🔥", "🥰", "😍", "😘", "🌹" -> ReactionScenario.HEARTS
    "🎉", "🥳", "🤩", "🍾", "🏆", "🎯" -> ReactionScenario.CELEBRATION
    "🔥", "⚡", "✨", "💎", "😈" -> ReactionScenario.FIRE
    "😂", "🤣" -> ReactionScenario.LAUGH
    "👍", "👏", "💯", "👌", "🤝", "🫡", "🙏" -> ReactionScenario.PRAISE
    "😢", "😭", "🥺", "💔", "🫠" -> ReactionScenario.SADNESS
    "😮", "😱", "🤯", "‼️", "‼", "❓" -> ReactionScenario.SHOCK
    "👎", "🤬", "🤡", "💩", "🤮", "🖕" -> ReactionScenario.NEGATIVE
    else -> ReactionScenario.EMOJI_BURST
}

private data class ReactionParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val xBias: Float,
    val sizePx: Float,
    val color: Color,
    val spinDeg: Float,
    val delayFrac: Float,
    val isHeroGlyph: Boolean,
)

private val RGB_HALO_SPECTRUM = listOf(
    Color(0xFFFF2D55),
    Color(0xFFFF9500),
    Color(0xFFFFCC00),
    Color(0xFF34C759),
    Color(0xFF00C7BE),
    Color(0xFF007AFF),
    Color(0xFFAF52DE),
    Color(0xFFFF2D55),
)

/**
 * Telegram-inspired non-blocking burst animation erupting straight from the reacted message
 * bubble [origin] (with an expanding RGB halo ring and category-matched particle physics).
 */
@Composable
fun ReactionEffectOverlay(
    emoji: String?,
    nonce: Int,
    origin: Offset? = null,
    liteMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (emoji.isNullOrBlank() || nonce <= 0) return

    val scenario = remember(emoji) { scenarioForEmoji(emoji) }
    val progress = remember(nonce) { Animatable(0f) }
    val textMeasurer = rememberTextMeasurer()

    val heroLayout = remember(emoji) {
        textMeasurer.measure(text = emoji, style = TextStyle(fontSize = 52.sp))
    }
    val miniLayout = remember(emoji) {
        textMeasurer.measure(text = emoji, style = TextStyle(fontSize = 21.sp))
    }

    val particles = remember(emoji, nonce, liteMode) {
        val count = if (liteMode) 14 else 26
        val rng = Random(nonce * 9973L + emoji.hashCode())
        val palette = when (scenario) {
            ReactionScenario.HEARTS -> listOf(
                Color(0xFFFF2D55), Color(0xFFFF375F), Color(0xFFFF6482), Color(0xFFFF9BB0),
            )
            ReactionScenario.CELEBRATION -> listOf(
                Color(0xFF007AFF), Color(0xFF34C759), Color(0xFFFFCC00),
                Color(0xFFFF2D55), Color(0xFFAF52DE), Color(0xFF5AC8FA),
            )
            ReactionScenario.FIRE -> listOf(
                Color(0xFFFF6B00), Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFFFF3B30),
            )
            ReactionScenario.LAUGH -> listOf(
                Color(0xFFFFCC00), Color(0xFFFF9500), Color(0xFF5AC8FA),
            )
            ReactionScenario.PRAISE -> listOf(
                Color(0xFFFFD60A), Color(0xFF34C759), Color(0xFF0A84FF), Color(0xFFFF9F0A),
            )
            ReactionScenario.SADNESS -> listOf(
                Color(0xFF64D2FF), Color(0xFF0A84FF), Color(0xFF5E5CE6),
            )
            ReactionScenario.SHOCK -> listOf(
                Color(0xFFFFD60A), Color(0xFFFF375F), Color(0xFFBF5AF2), Color(0xFF5AC8FA),
            )
            ReactionScenario.NEGATIVE -> listOf(
                Color(0xFFFF453A), Color(0xFFFF9F0A), Color(0xFFAF52DE),
            )
            ReactionScenario.EMOJI_BURST -> listOf(
                Color(0xFFFFD60A), Color(0xFF5AC8FA), Color(0xFFFF6482), Color(0xFF34C759),
            )
        }

        List(count) { idx ->
            // Upper-hemisphere fountain bias (-165°..-15°) mixed with 360° scatter so it erupts cleanly from any bubble
            val fountainAngle = ((-165f + rng.nextFloat() * 150f) * PI.toFloat() / 180f)
            val fullAngle = (rng.nextFloat() * 2f * PI.toFloat())
            ReactionParticle(
                angleRad = if (idx % 3 != 0) fountainAngle else fullAngle,
                speedFactor = 0.60f + rng.nextFloat() * 0.85f,
                xBias = (rng.nextFloat() - 0.5f) * 0.90f,
                sizePx = 9f + rng.nextFloat() * 13f,
                color = palette[idx % palette.size],
                spinDeg = (rng.nextFloat() - 0.5f) * 320f,
                delayFrac = rng.nextFloat() * 0.12f,
                isHeroGlyph = idx % 2 == 0,
            )
        }
    }

    LaunchedEffect(nonce, emoji) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (liteMode) 880 else 1180,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val rawT = progress.value
        if (rawT <= 0f || rawT >= 1f) return@Canvas

        val originX = (origin?.x ?: (size.width * 0.5f)).coerceIn(52f, size.width - 52f)
        val originY = (origin?.y ?: (size.height * 0.48f)).coerceIn(96f, size.height - 96f)

        // Smooth spring-like pop from the bubble -> heartbeat -> gentle rise & fade
        val heroPop = when {
            rawT < 0.16f -> (rawT / 0.16f) * 1.28f
            rawT < 0.32f -> 1.28f - ((rawT - 0.16f) / 0.16f) * 0.28f
            rawT < 0.48f -> 1.0f + sin(((rawT - 0.32f) / 0.16f) * PI.toFloat()) * 0.15f
            else -> 1.0f + (rawT - 0.48f) * 0.12f
        }
        val heroAlpha = when {
            rawT < 0.10f -> (rawT / 0.10f)
            rawT < 0.66f -> 1f
            else -> ((1f - rawT) / 0.34f).coerceIn(0f, 1f)
        }

        val heroYOffset = when (scenario) {
            ReactionScenario.FIRE -> -rawT * size.height * 0.16f
            ReactionScenario.SADNESS -> rawT * size.height * 0.09f - sin(rawT * PI.toFloat()) * 24f
            ReactionScenario.NEGATIVE -> sin(rawT * PI.toFloat() * 5f) * 7f - sin(rawT * PI.toFloat()) * 32f
            else -> -sin(rawT * PI.toFloat() * 0.85f) * size.height * 0.09f
        }
        val heroXOffset = when (scenario) {
            ReactionScenario.SHOCK, ReactionScenario.NEGATIVE -> sin(rawT * PI.toFloat() * 9f) * 10f * (1f - rawT)
            ReactionScenario.LAUGH -> sin(rawT * PI.toFloat() * 6f) * 7f * (1f - rawT)
            else -> 0f
        }

        // Expanding RGB spectrum shockwave directly around the reacted bubble
        val ringRadius = (0.04f + rawT * 0.34f) * size.minDimension
        val ringAlpha = ((1f - rawT) * 0.52f).coerceIn(0f, 0.52f)
        val ringBrush = Brush.sweepGradient(
            colors = RGB_HALO_SPECTRUM.map { it.copy(alpha = ringAlpha) },
            center = Offset(originX, originY),
        )
        rotate(degrees = rawT * 180f, pivot = Offset(originX, originY)) {
            drawCircle(
                brush = ringBrush,
                radius = ringRadius,
                center = Offset(originX, originY),
                style = Stroke(width = (1f - rawT) * 9f + 1.5f),
            )
        }

        // Fountain particles erupting outward from the target bubble
        particles.forEach { p ->
            val pt = ((rawT - p.delayFrac) / (1f - p.delayFrac)).coerceIn(0f, 1f)
            if (pt <= 0f) return@forEach
            val pAlpha = when {
                pt < 0.14f -> pt / 0.14f
                else -> (1f - (pt - 0.14f) / 0.86f).coerceIn(0f, 1f)
            }
            val spread = size.minDimension * 0.48f * p.speedFactor
            val px: Float
            val py: Float

            when (scenario) {
                ReactionScenario.FIRE -> {
                    px = originX + p.xBias * size.width * 0.45f + sin(pt * 6f + p.angleRad) * 16f
                    py = originY - pt * size.height * 0.40f * p.speedFactor
                }
                ReactionScenario.SADNESS -> {
                    px = originX + p.xBias * size.width * 0.42f
                    py = originY - sin(pt * PI.toFloat() * 0.5f) * 30f + (pt * pt) * size.height * 0.32f * p.speedFactor
                }
                ReactionScenario.CELEBRATION -> {
                    val burst = pt * spread * 1.15f
                    px = originX + cos(p.angleRad) * burst
                    py = originY + sin(p.angleRad) * burst + (pt * pt) * size.height * 0.22f
                }
                else -> {
                    val dist = pt * spread
                    px = originX + cos(p.angleRad) * dist
                    py = originY + sin(p.angleRad) * dist + (pt * pt) * size.height * 0.10f
                }
            }

            if (p.isHeroGlyph && scenario != ReactionScenario.CELEBRATION) {
                withTransform({
                    translate(left = px, top = py)
                    rotate(degrees = pt * p.spinDeg * 0.35f, pivot = Offset.Zero)
                    val s = 0.68f + (1f - pt) * 0.42f
                    scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
                }) {
                    drawText(
                        textLayoutResult = miniLayout,
                        topLeft = Offset(-miniLayout.size.width / 2f, -miniLayout.size.height / 2f),
                        alpha = pAlpha,
                    )
                }
            } else {
                rotate(degrees = pt * p.spinDeg, pivot = Offset(px, py)) {
                    when (scenario) {
                        ReactionScenario.HEARTS -> {
                            val s = p.sizePx * 1.1f
                            val heartPath = Path().apply {
                                moveTo(px, py + s * 0.35f)
                                cubicTo(px - s * 0.65f, py - s * 0.25f, x2 = px - s * 0.85f, y2 = py - s * 0.85f, x3 = px, y3 = py - s * 0.35f)
                                cubicTo(px + s * 0.85f, py - s * 0.85f, px + s * 0.65f, py - s * 0.25f, px, py + s * 0.35f)
                                close()
                            }
                            drawPath(heartPath, color = p.color.copy(alpha = pAlpha))
                        }
                        ReactionScenario.CELEBRATION -> {
                            drawRect(
                                color = p.color.copy(alpha = pAlpha),
                                topLeft = Offset(px - p.sizePx * 0.5f, py - p.sizePx * 0.28f),
                                size = Size(p.sizePx, p.sizePx * 0.56f),
                            )
                        }
                        ReactionScenario.SADNESS -> {
                            val drop = Path().apply {
                                moveTo(px, py - p.sizePx * 0.7f)
                                cubicTo(px + p.sizePx * 0.45f, py, px + p.sizePx * 0.45f, py + p.sizePx * 0.55f, px, py + p.sizePx * 0.55f)
                                cubicTo(px - p.sizePx * 0.45f, py + p.sizePx * 0.55f, px - p.sizePx * 0.45f, py, px, py - p.sizePx * 0.7f)
                                close()
                            }
                            drawPath(drop, color = p.color.copy(alpha = pAlpha * 0.85f))
                        }
                        else -> {
                            drawCircle(
                                color = p.color.copy(alpha = pAlpha * 0.9f),
                                radius = p.sizePx * 0.36f,
                                center = Offset(px, py),
                            )
                        }
                    }
                }
            }
        }

        // Large central hero emoji emerging directly from the bubble
        withTransform({
            translate(left = originX + heroXOffset, top = originY + heroYOffset)
            scale(scaleX = heroPop, scaleY = heroPop, pivot = Offset.Zero)
        }) {
            drawText(
                textLayoutResult = heroLayout,
                topLeft = Offset(-heroLayout.size.width / 2f, -heroLayout.size.height / 2f),
                alpha = heroAlpha,
            )
        }
    }
}
