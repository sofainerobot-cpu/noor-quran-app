package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class LightParticle(
    val startXRatio: Float,
    val startYRatio: Float,
    val angleRad: Float,
    val speed: Float,
    val radiusDp: Float,
    val color: Color
)

/**
 * Radiant gold & emerald light-particle celebration shown upon completing a Surah,
 * logging a Khatmah milestone, or memorizing a Hifz unit.
 */
@Composable
fun LightConfettiOverlay(
    message: String?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = message != null
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(2026)
        val palette = listOf(
            Color(0xFFF6D988),
            Color(0xFFDFB96B),
            Color(0xFF5CC9A7),
            Color(0xFF148F77),
            Color(0xFFFFFFFF)
        )
        List(56) { idx ->
            LightParticle(
                startXRatio = 0.25f + rng.nextFloat() * 0.5f,
                startYRatio = 0.28f + rng.nextFloat() * 0.25f,
                angleRad = (rng.nextFloat() * 2.0 * PI).toFloat(),
                speed = 180f + rng.nextFloat() * 360f,
                radiusDp = 3f + rng.nextFloat() * 5.5f,
                color = palette[idx % palette.size]
            )
        }
    }

    LaunchedEffect(message) {
        if (message != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 2100, easing = LinearEasing))
            delay(150)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(tween(260)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            // progress is read inside the draw lambda only, so each animation
            // frame invalidates just the Canvas, not the whole overlay/message.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = progress.value
                val alpha = (1f - t).coerceIn(0f, 1f)
                particles.forEach { p ->
                    val cx = size.width * p.startXRatio + cos(p.angleRad) * p.speed * t
                    val cy = size.height * p.startYRatio + sin(p.angleRad) * p.speed * t + (210f * t * t)
                    val radius = p.radiusDp.dp.toPx() * (1f - t * 0.35f)
                    drawCircle(
                        color = p.color.copy(alpha = alpha * 0.32f),
                        radius = radius * 2.2f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }
            }

            if (message != null) {
                Row(
                    modifier = Modifier
                        .padding(top = 64.dp, start = 24.dp, end = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xEE0E5A47), Color(0xEE148F77))
                            )
                        )
                        .border(1.2.dp, Color(0xFFDFB96B), RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFF6D988),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
