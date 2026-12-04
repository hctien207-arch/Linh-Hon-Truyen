package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ArtworkStyle
import com.example.model.Story
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ObsidianBg
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StoryArtwork(
    story: Story,
    modifier: Modifier = Modifier,
    showVignette: Boolean = true
) {
    Box(modifier = modifier.background(ObsidianBg)) {
        if (story.coverDrawableRes != null) {
            Image(
                painter = painterResource(id = story.coverDrawableRes),
                contentDescription = story.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            ProceduralMysticArt(
                style = story.artwork,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showVignette) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.10f),
                                Color.Black.copy(alpha = 0.28f),
                                ObsidianBg.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun ProceduralMysticArt(
    style: ArtworkStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (style) {
            ArtworkStyle.AMULET_CURSE -> {
                // Deep crimson & obsidian ritual seal
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF3B0D14), Color(0xFF140B12), Color(0xFF09090B)),
                        center = Offset(w * 0.5f, h * 0.42f),
                        radius = w * 0.85f
                    )
                )
                val cx = w * 0.5f
                val cy = h * 0.46f
                val r = minOf(w, h) * 0.31f
                drawCircle(
                    color = CrimsonAccent.copy(alpha = 0.55f),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.5f)
                )
                drawCircle(
                    color = CandleAmber.copy(alpha = 0.45f),
                    radius = r * 0.72f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2f)
                )
                // 8-point sacred talisman geometry
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val x1 = cx + (r * 0.25f * cos(angle)).toFloat()
                    val y1 = cy + (r * 0.25f * sin(angle)).toFloat()
                    val x2 = cx + (r * 0.96f * cos(angle)).toFloat()
                    val y2 = cy + (r * 0.96f * sin(angle)).toFloat()
                    drawLine(
                        color = CandleAmberGlow.copy(alpha = 0.48f),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 2f
                    )
                }
                // Central paper talisman strip
                val talismanW = w * 0.14f
                val talismanH = h * 0.44f
                drawRoundRect(
                    color = Color(0xFF2B1B12),
                    topLeft = Offset(cx - talismanW / 2, cy - talismanH / 2),
                    size = Size(talismanW, talismanH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = CandleAmber.copy(alpha = 0.7f),
                    topLeft = Offset(cx - talismanW / 2, cy - talismanH / 2),
                    size = Size(talismanW, talismanH),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 2f)
                )
                // Mist ribbons
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xAA09090B)),
                        startY = h * 0.65f,
                        endY = h
                    )
                )
            }

            ArtworkStyle.RIVER_SHRINE -> {
                // Midnight indigo river with drifting warm candle lanterns
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A101E), Color(0xFF101927), Color(0xFF09090B))
                    )
                )
                // Pale crescent moon
                drawCircle(
                    color = Color(0xFFE7DFC8).copy(alpha = 0.85f),
                    radius = minOf(w, h) * 0.14f,
                    center = Offset(w * 0.76f, h * 0.24f)
                )
                drawCircle(
                    color = Color(0xFF0B1220),
                    radius = minOf(w, h) * 0.12f,
                    center = Offset(w * 0.80f, h * 0.21f)
                )
                // Distant river bank silhouette
                val bankPath = Path().apply {
                    moveTo(0f, h * 0.62f)
                    quadraticTo(w * 0.35f, h * 0.50f, w * 0.7f, h * 0.60f)
                    lineTo(w, h * 0.56f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(bankPath, color = Color(0xFF090C12))

                // Glowing floating flower lanterns (hoa đăng)
                val lanterns = listOf(
                    Triple(0.24f, 0.74f, 1.0f),
                    Triple(0.48f, 0.80f, 1.2f),
                    Triple(0.68f, 0.70f, 0.85f),
                    Triple(0.36f, 0.66f, 0.7f)
                )
                lanterns.forEach { (lx, ly, scale) ->
                    val center = Offset(w * lx, h * ly)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CandleAmberGlow.copy(alpha = 0.65f), Color.Transparent),
                            center = center,
                            radius = 38f * scale
                        ),
                        radius = 38f * scale,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFFFDE68A),
                        radius = 6f * scale,
                        center = center
                    )
                }
            }

            else -> {
                // Hospital corridor / haunted midnight dial
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF101318), Color(0xFF181115), Color(0xFF09090B)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )
                // Corridor perspective lines
                val vx = w * 0.5f
                val vy = h * 0.44f
                val lineColor = Color(0xFF2E323D)
                drawLine(lineColor, Offset(0f, 0f), Offset(vx - w * 0.14f, vy - h * 0.16f), 2f)
                drawLine(lineColor, Offset(w, 0f), Offset(vx + w * 0.14f, vy - h * 0.16f), 2f)
                drawLine(lineColor, Offset(0f, h), Offset(vx - w * 0.14f, vy + h * 0.22f), 2f)
                drawLine(lineColor, Offset(w, h), Offset(vx + w * 0.14f, vy + h * 0.22f), 2f)

                drawRect(
                    color = Color(0xFF0D090B),
                    topLeft = Offset(vx - w * 0.14f, vy - h * 0.16f),
                    size = Size(w * 0.28f, h * 0.38f)
                )
                // Crimson warning glow & clock
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CrimsonAccent.copy(alpha = 0.48f), Color.Transparent),
                        center = Offset(vx, vy),
                        radius = w * 0.34f
                    ),
                    radius = w * 0.34f,
                    center = Offset(vx, vy)
                )
                drawCircle(
                    color = Color(0xFFE5E0D5).copy(alpha = 0.72f),
                    radius = minOf(w, h) * 0.11f,
                    center = Offset(vx, h * 0.24f),
                    style = Stroke(width = 2.5f)
                )
                drawLine(
                    color = CrimsonGlow,
                    start = Offset(vx, h * 0.24f),
                    end = Offset(vx, h * 0.17f),
                    strokeWidth = 2.5f
                )
                drawLine(
                    color = CandleAmberGlow,
                    start = Offset(vx, h * 0.24f),
                    end = Offset(vx + minOf(w, h) * 0.06f, h * 0.26f),
                    strokeWidth = 2f
                )
            }
        }
    }
}

@Composable
fun RotatingVinylArtwork(
    story: Story,
    isPlaying: Boolean,
    size: Dp = 230.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_spin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_angle"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val appliedAngle = if (isPlaying) angle else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size + 30.dp)
    ) {
        // Subtle crimson & amber aura behind vinyl
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrimsonAccent.copy(alpha = if (isPlaying) 0.34f * glowPulse else 0.14f),
                        CandleAmber.copy(alpha = if (isPlaying) 0.18f * glowPulse else 0.08f),
                        Color.Transparent
                    )
                )
            )
        }

        // Vinyl outer grooves + cover artwork
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .rotate(appliedAngle)
                .clip(CircleShape)
                .background(Color(0xFF0E0E13))
                .border(2.dp, Color(0xFF282834), CircleShape)
        ) {
            StoryArtwork(
                story = story,
                showVignette = false,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .clip(CircleShape)
            )
            // Center spindle hole
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(ObsidianBg)
                    .border(2.dp, CandleAmber.copy(alpha = 0.8f), CircleShape)
            )
        }
    }
}

@Composable
fun AudioWaveformVisualizer(
    isPlaying: Boolean,
    ambientEnergy: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 22
) {
    val active = isPlaying || ambientEnergy > 0.02f
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        for (i in 0 until barCount) {
            val factor = if (active) {
                val base = 0.35f + 0.55f * absWave(phase + i * 0.55f)
                (base + ambientEnergy * 0.35f).coerceIn(0.18f, 1f)
            } else {
                0.16f
            }
            val barColor = if (i % 3 == 0) CandleAmberGlow else CrimsonAccent
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp * factor)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (active) barColor.copy(alpha = 0.88f)
                        else barColor.copy(alpha = 0.25f)
                    )
            )
        }
    }
}

private fun absWave(radians: Float): Float {
    val s = sin(radians.toDouble())
    return kotlin.math.abs(s).toFloat()
}
