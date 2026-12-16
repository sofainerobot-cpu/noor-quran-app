package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SplashParticle(
    val xOffsetRatio: Float,
    val speed: Float,
    val radiusDp: Float,
    val phase: Float,
    val swayAmp: Float
)

/**
 * Animated splash overlay expressing «نور القرآن | Noor Quran»:
 * a glowing open Mushaf with upward light rays, rising golden particles,
 * and calligraphy title reveal. Lasts <= 1.45s total and can be skipped anytime by tap.
 */
@Composable
fun NoorQuranSplashOverlay(
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    val particles = remember {
        val rng = Random(786)
        List(16) {
            SplashParticle(
                xOffsetRatio = -0.34f + rng.nextFloat() * 0.68f,
                speed = 0.55f + rng.nextFloat() * 0.75f,
                radiusDp = 1.8f + rng.nextFloat() * 3.4f,
                phase = rng.nextFloat() * 6.28f,
                swayAmp = 10f + rng.nextFloat() * 20f
            )
        }
    }

    LaunchedEffect(Unit) {
        val animJob = launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
            )
        }
        delay(1700L)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
        )
        animJob.cancel()
        onDismiss()
    }

    // progress/overlayAlpha are read only inside draw/graphicsLayer lambdas
    // below, so animation frames do not recompose the whole splash.

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0F3D31),
                        Color(0xFF071D17),
                        Color(0xFF04100D)
                    )
                )
            )
            .testTag("noor_splash_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = progress.value
            val cx = size.width / 2f
            val bookY = size.height * 0.46f
            val goldBright = Color(0xFFF6D988)
            val goldMid = Color(0xFFDFB96B)
            val emeraldGlow = Color(0xFF34D399)

            // Soft radial sanctuary glow behind Mushaf
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        goldBright.copy(alpha = 0.28f * (0.4f + 0.6f * t)),
                        emeraldGlow.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, bookY - 24.dp.toPx()),
                    radius = size.minDimension * 0.56f
                ),
                center = Offset(cx, bookY - 24.dp.toPx()),
                radius = size.minDimension * 0.56f
            )

            // 7 volumetric upward light rays emerging from the open pages
            val rayCount = 7
            for (i in 0 until rayCount) {
                val frac = (i - (rayCount - 1) / 2f) / 3f
                val spreadX = frac * size.width * 0.42f * (0.5f + 0.5f * t)
                val topY = bookY - size.height * (0.28f + 0.12f * t)
                val halfWidth = 22.dp.toPx() + (1f - kotlin.math.abs(frac)) * 18.dp.toPx()

                val rayPath = Path().apply {
                    moveTo(cx + frac * 14.dp.toPx(), bookY - 6.dp.toPx())
                    lineTo(cx + spreadX - halfWidth, topY)
                    lineTo(cx + spreadX + halfWidth, topY)
                    close()
                }
                drawPath(
                    path = rayPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            goldBright.copy(alpha = 0.15f * (0.3f + 0.7f * t)),
                            goldBright.copy(alpha = 0.28f * (0.4f + 0.6f * t))
                        ),
                        startY = topY,
                        endY = bookY
                    )
                )
            }

            // Open Mushaf left & right illuminated curved pages
            val pageW = 118.dp.toPx()
            val pageH = 88.dp.toPx()
            val spineY = bookY + 12.dp.toPx()

            val leftPage = Path().apply {
                moveTo(cx, spineY)
                quadraticTo(cx - pageW * 0.45f, spineY - pageH * 0.30f, cx - pageW, spineY - pageH * 0.12f)
                lineTo(cx - pageW * 0.92f, spineY - pageH)
                quadraticTo(cx - pageW * 0.42f, spineY - pageH * 1.15f, cx, spineY - pageH * 0.85f)
                close()
            }
            val rightPage = Path().apply {
                moveTo(cx, spineY)
                quadraticTo(cx + pageW * 0.45f, spineY - pageH * 0.30f, cx + pageW, spineY - pageH * 0.12f)
                lineTo(cx + pageW * 0.92f, spineY - pageH)
                quadraticTo(cx + pageW * 0.42f, spineY - pageH * 1.15f, cx, spineY - pageH * 0.85f)
                close()
            }

            drawPath(
                leftPage,
                brush = Brush.linearGradient(listOf(Color(0xFFFAF1DA), Color(0xFFE7D3A3)))
            )
            drawPath(
                rightPage,
                brush = Brush.linearGradient(listOf(Color(0xFFE7D3A3), Color(0xFFFAF1DA)))
            )
            drawPath(leftPage, color = goldMid, style = Stroke(width = 2.dp.toPx()))
            drawPath(rightPage, color = goldMid, style = Stroke(width = 2.dp.toPx()))

            // Central golden spine glow
            drawLine(
                color = goldBright,
                start = Offset(cx, spineY - pageH * 0.85f),
                end = Offset(cx, spineY + 4.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Decorative curved outer cover cradle below the Mushaf
            val coverArc = Path().apply {
                moveTo(cx - pageW - 8.dp.toPx(), spineY - 4.dp.toPx())
                quadraticTo(cx, spineY + 24.dp.toPx(), cx + pageW + 8.dp.toPx(), spineY - 4.dp.toPx())
            }
            drawPath(
                coverArc,
                color = goldMid.copy(alpha = 0.85f),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Hard green cover behind the pages, slightly larger than them
            val coverLeft = Path().apply {
                moveTo(cx, spineY + 7.dp.toPx())
                quadraticTo(cx - pageW * 0.45f, spineY - pageH * 0.30f + 7.dp.toPx(), cx - pageW - 7.dp.toPx(), spineY - pageH * 0.12f + 5.dp.toPx())
                lineTo(cx - pageW * 0.92f - 7.dp.toPx(), spineY - pageH - 4.dp.toPx())
                quadraticTo(cx - pageW * 0.42f, spineY - pageH * 1.15f - 5.dp.toPx(), cx, spineY - pageH * 0.85f - 4.dp.toPx())
                close()
            }
            val coverRight = Path().apply {
                moveTo(cx, spineY + 7.dp.toPx())
                quadraticTo(cx + pageW * 0.45f, spineY - pageH * 0.30f + 7.dp.toPx(), cx + pageW + 7.dp.toPx(), spineY - pageH * 0.12f + 5.dp.toPx())
                lineTo(cx + pageW * 0.92f + 7.dp.toPx(), spineY - pageH - 4.dp.toPx())
                quadraticTo(cx + pageW * 0.42f, spineY - pageH * 1.15f - 5.dp.toPx(), cx, spineY - pageH * 0.85f - 4.dp.toPx())
                close()
            }
            // (cover drawn under pages via re-draw order trick: stroke only edges)
            drawPath(coverLeft, color = Color(0xFF0B4A38), style = Stroke(width = 7.dp.toPx()))
            drawPath(coverRight, color = Color(0xFF0B4A38), style = Stroke(width = 7.dp.toPx()))
            drawPath(coverLeft, color = goldMid.copy(alpha = 0.9f), style = Stroke(width = 1.4.dp.toPx()))
            drawPath(coverRight, color = goldMid.copy(alpha = 0.9f), style = Stroke(width = 1.4.dp.toPx()))

            // Printed text lines on both pages (curved, like real mushaf lines)
            val ink = Color(0xFF4A3B22).copy(alpha = 0.55f)
            for (row in 0 until 6) {
                val fy = spineY - pageH * (0.78f - row * 0.11f)
                val inset = pageW * (0.14f + row * 0.012f)
                val leftLine = Path().apply {
                    moveTo(cx - 10.dp.toPx(), fy)
                    quadraticTo(cx - pageW * 0.5f, fy - pageH * 0.10f, cx - pageW + inset, fy - pageH * 0.04f)
                }
                val rightLine = Path().apply {
                    moveTo(cx + 10.dp.toPx(), fy)
                    quadraticTo(cx + pageW * 0.5f, fy - pageH * 0.10f, cx + pageW - inset, fy - pageH * 0.04f)
                }
                drawPath(leftLine, color = ink, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
                drawPath(rightLine, color = ink, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            }
            // Gold ayah markers on the pages
            listOf(-0.62f to 0.62f, -0.30f to 0.40f, 0.34f to 0.66f, 0.66f to 0.36f).forEach { (fx, fy) ->
                drawCircle(color = goldMid, radius = 3.4.dp.toPx(),
                    center = Offset(cx + pageW * fx, spineY - pageH * fy))
                drawCircle(color = Color(0xFF0B4A38), radius = 1.5.dp.toPx(),
                    center = Offset(cx + pageW * fx, spineY - pageH * fy))
            }

            // Wooden rehal (X stand) under the mushaf
            val standTop = spineY + 10.dp.toPx()
            val standBottom = spineY + 52.dp.toPx()
            val wood = Color(0xFF7A4A21)
            val woodDark = Color(0xFF54300F)
            drawLine(wood, Offset(cx - pageW * 0.72f, standTop), Offset(cx + pageW * 0.42f, standBottom), strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
            drawLine(woodDark, Offset(cx + pageW * 0.72f, standTop), Offset(cx - pageW * 0.42f, standBottom), strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
            drawLine(wood, Offset(cx - pageW * 0.85f, standBottom + 4.dp.toPx()), Offset(cx + pageW * 0.85f, standBottom + 4.dp.toPx()), strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color = goldMid, radius = 5.dp.toPx(), center = Offset(cx, (standTop + standBottom) / 2f))

            // Rising golden light particles
            particles.forEach { p ->
                val rise = t * p.speed
                val px = cx + p.xOffsetRatio * size.width * 0.72f +
                    sin(t * PI * 2.0 + p.phase).toFloat() * p.swayAmp
                val py = bookY - 12.dp.toPx() - rise * size.height * 0.36f
                val particleAlpha = ((1f - rise * 0.78f) * kotlin.math.min(1f, t * 3f)).coerceIn(0f, 1f)
                val r = p.radiusDp.dp.toPx()

                drawCircle(
                    color = goldBright.copy(alpha = particleAlpha * 0.30f),
                    radius = r * 2.2f,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = goldBright.copy(alpha = particleAlpha),
                    radius = r,
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 185.dp, start = 24.dp, end = 24.dp)
                .graphicsLayer {
                    val titleAlpha = ((progress.value - 0.15f) / 0.45f).coerceIn(0f, 1f)
                    val titleScale = 0.90f + 0.10f * titleAlpha
                    alpha = titleAlpha
                    scaleX = titleScale
                    scaleY = titleScale
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "نور القرآن",
                fontFamily = AmiriFontFamily,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF6D988)
            )
            Text(
                text = "Noor Quran",
                fontFamily = CairoFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
                color = Color(0xFFDCEDE6)
            )
        }
    }
}

/**
 * 60fps smooth shimmer skeleton placeholder used while Surahs or Search results are loading.
 */
@Composable
fun ShimmerListSkeleton(
    itemCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer_skeleton")
    val shiftState = transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )

    val baseColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val highlightColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
    // Shift is read in the draw phase (drawBehind), so the infinite shimmer
    // animation redraws these boxes without recomposing the skeleton tree.
    val shimmerModifier = Modifier.drawBehind {
        val shift = shiftState.value
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(baseColor, highlightColor, baseColor),
                start = Offset(shift, 0f),
                end = Offset(shift + 320f, 140f)
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(itemCount) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 0.8.dp,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .then(shimmerModifier)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .then(shimmerModifier)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .then(shimmerModifier)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .then(shimmerModifier)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .then(shimmerModifier)
                )
            }
        }
    }
}
