package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Splash identity adopted from Sofiane's final reference image
 * (2026-12-17): deep emerald scene inside a gold Islamic arch, hanging
 * lanterns, crescent, mosque silhouette, and an open mushaf on a rehal
 * emanating golden light, with «نور القرآن / Noor Quran» illuminated
 * after the mushaf opens.
 *
 * The design is NOT the reference raster: it is recreated as independent
 * animated layers (backdrop, light, mushaf body + page layers, particles,
 * name), each drawn from the shared timeline progress:
 * scene fades in -> mushaf appears centre -> pages open with perspective
 * (covers swing, a page turns) -> golden light + particles spread ->
 * name materialises with a soft golden illumination -> light fills the
 * screen -> fade into Home. Total <= 2s, never blocks entry, no tap text.
 * [previewProgress] freezes a stage for screenshot tests.
 */

private val GoldBright = Color(0xFFF8E19A)
private val GoldMid = Color(0xFFDFB96B)
private val GoldDeep = Color(0xFFB8862E)
private val EmeraldDeep = Color(0xFF04120D)
private val EmeraldMid = Color(0xFF0A3527)
private val EmeraldGlow = Color(0xFF1E7A55)
private val Cream = Color(0xFFFAF1DA)
private val CreamShade = Color(0xFFE3CB96)

private fun smooth(t: Float, a: Float, b: Float): Float {
    val x = ((t - a) / (b - a)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

private fun lerp(a: Float, b: Float, f: Float): Float = a + (b - a) * f

/** Shared geometry so every independent layer agrees on the mushaf. */
private class SplashGeom(val w: Float, val h: Float, val t: Float, val dp: Float) {
    val scene = smooth(t, 0f, 0.20f)
    val appear = smooth(t, 0.04f, 0.24f)
    val open = smooth(t, 0.16f, 0.58f)
    val glow = smooth(t, 0.46f, 0.92f)
    val name = smooth(t, 0.60f, 0.87f)
    val wash = smooth(t, 0.82f, 1f)
    val cx = w / 2f
    // Mushaf appears near centre, then settles lower (reference layout)
    // as it opens, leaving the upper centre for the illuminated name.
    val spineY = lerp(h * 0.56f, h * 0.735f, smooth(t, 0.28f, 0.80f)) +
        (1f - appear) * 16f * dp
    val scale = 0.80f + 0.20f * appear
    val pageW = min(w * 0.385f, 164f * dp) * scale
    val pageH = pageW * 0.70f
}

@Composable
fun NoorQuranSplashOverlay(
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    previewProgress: Float? = null
) {
    val progress = remember { Animatable(previewProgress ?: 0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        if (previewProgress != null) return@LaunchedEffect
        val animJob = launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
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

    // progress is read only inside draw/graphicsLayer lambdas, so frames
    // redraw layers without recomposing the splash tree.
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF083324), Color(0xFF041A12), EmeraldDeep)
                )
            )
            .testTag("noor_splash_overlay")
    ) {
        Canvas(Modifier.fillMaxSize()) { drawBackdropLayer(progress.value) }
        Canvas(Modifier.fillMaxSize()) { drawLightLayer(progress.value) }
        Canvas(Modifier.fillMaxSize()) { drawMushafLayer(progress.value) }
        Canvas(Modifier.fillMaxSize()) { drawParticlesLayer(progress.value) }
        SplashNameLayer(isArabicUi = isArabicUi, progress = { progress.value })
        Canvas(Modifier.fillMaxSize()) {
            val g = SplashGeom(size.width, size.height, progress.value, 1.dp.toPx())
            if (g.wash > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldBright.copy(alpha = 0.13f * g.wash),
                            GoldMid.copy(alpha = 0.06f * g.wash),
                            Color.Transparent
                        ),
                        center = Offset(g.cx, g.spineY - g.pageH * 0.4f),
                        radius = size.maxDimension * (0.30f + 0.85f * g.wash)
                    )
                )
            }
        }
    }
}

// ---------------------------------------------------------------- backdrop

private fun DrawScope.drawBackdropLayer(t: Float) {
    val dp = 1.dp.toPx()
    val g = SplashGeom(size.width, size.height, t, dp)
    val w = size.width
    val h = size.height
    val a = g.scene

    // Emerald sanctuary glow, brighter behind mosque/name like reference.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                EmeraldGlow.copy(alpha = 0.30f * a),
                EmeraldMid.copy(alpha = 0.25f * a),
                Color.Transparent
            ),
            center = Offset(g.cx, h * 0.30f),
            radius = w * 0.85f
        )
    )

    // Stars.
    val rng = Random(1448)
    repeat(46) {
        val x = rng.nextFloat() * w
        val y = rng.nextFloat() * h * 0.55f
        val r = (0.7f + rng.nextFloat() * 1.5f) * dp
        val tw = 0.35f + 0.65f * abs(sin(t * 6f + it * 1.7f))
        drawCircle(GoldBright.copy(alpha = 0.55f * a * tw), r, Offset(x, y))
    }

    // Pointed Islamic arch frame, clear of the status bar.
    val inset = 13f * dp
    val archTop = maxOf(34f * dp, h * 0.038f)
    val springY = h * 0.24f
    fun archPath(ins: Float, top: Float): Path = Path().apply {
        moveTo(ins, h - ins)
        lineTo(ins, springY)
        cubicTo(ins, h * 0.10f, w * 0.24f, top + h * 0.035f, g.cx, top)
        cubicTo(w * 0.76f, top + h * 0.035f, w - ins, h * 0.10f, w - ins, springY)
        lineTo(w - ins, h - ins)
    }
    drawPath(
        archPath(inset, archTop),
        brush = Brush.verticalGradient(listOf(GoldBright, GoldDeep)),
        style = Stroke(width = 2.6f * dp), alpha = a
    )
    drawPath(
        archPath(inset + 7f * dp, archTop + 8f * dp),
        color = GoldMid.copy(alpha = 0.45f * a),
        style = Stroke(width = 1.1f * dp)
    )
    // Arabesque diamonds in the top corners outside the arch.
    for (side in listOf(0, 1)) {
        for (i in 0 until 14) {
            val fx = (i % 5) / 5f
            val fy = (i / 5) / 3f
            val x = if (side == 0) (0.03f + fx * 0.20f) * w else (0.97f - fx * 0.20f) * w
            val y = (0.025f + fy * 0.11f) * h
            val r = 3.2f * dp
            val diamond = Path().apply {
                moveTo(x, y - r); lineTo(x + r, y); lineTo(x, y + r); lineTo(x - r, y); close()
            }
            drawPath(diamond, GoldMid.copy(alpha = 0.28f * a), style = Stroke(1f * dp))
        }
    }
    // Side columns with capitals.
    for (x in listOf(inset, w - inset)) {
        drawLine(
            EmeraldGlow.copy(alpha = 0.8f * a),
            Offset(x, springY), Offset(x, h - inset), strokeWidth = 5f * dp
        )
        drawRoundRect(
            GoldDeep.copy(alpha = 0.85f * a),
            topLeft = Offset(x - 6f * dp, springY - 5f * dp),
            size = Size(12f * dp, 10f * dp),
            cornerRadius = CornerRadius(3f * dp)
        )
    }

    drawCrescent(g, a)
    drawMosqueSilhouette(g, a)
    drawLantern(g, x = w * 0.115f, swayPhase = 0f)
    drawLantern(g, x = w * 0.885f, swayPhase = 2.1f)
    drawFoliage(g, left = true)
    drawFoliage(g, left = false)
}

private fun DrawScope.drawCrescent(g: SplashGeom, a: Float) {
    val dp = 1.dp.toPx()
    val r = min(g.w * 0.072f, 32f * dp)
    val center = Offset(g.cx, g.h * 0.108f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(GoldBright.copy(alpha = 0.35f * a), Color.Transparent),
            center = center, radius = r * 2.6f
        ),
        radius = r * 2.6f, center = center
    )
    val outer = Path().apply {
        addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r))
    }
    val bite = Path().apply {
        val c = Offset(center.x + r * 0.48f, center.y - r * 0.30f)
        val br = r * 0.86f
        addOval(Rect(c.x - br, c.y - br, c.x + br, c.y + br))
    }
    val crescent = Path().apply { op(outer, bite, PathOperation.Difference) }
    drawPath(
        crescent,
        brush = Brush.linearGradient(
            listOf(GoldBright, GoldDeep),
            start = Offset(center.x - r, center.y - r),
            end = Offset(center.x + r, center.y + r)
        ),
        alpha = a
    )
}

private fun DrawScope.drawMosqueSilhouette(g: SplashGeom, a: Float) {
    val dp = 1.dp.toPx()
    val base = g.h * 0.318f
    val fill = Color(0xFF052018).copy(alpha = 0.92f * a)
    val rim = GoldMid.copy(alpha = 0.40f * a)

    fun dome(cx: Float, width: Float, height: Float) {
        val p = Path().apply {
            moveTo(cx - width / 2f, base)
            cubicTo(
                cx - width / 2f, base - height * 0.72f,
                cx - width * 0.18f, base - height,
                cx, base - height
            )
            cubicTo(
                cx + width * 0.18f, base - height,
                cx + width / 2f, base - height * 0.72f,
                cx + width / 2f, base
            )
            close()
        }
        drawPath(p, fill)
        drawPath(p, rim, style = Stroke(1.2f * dp))
        // Finial.
        drawLine(rim, Offset(cx, base - height), Offset(cx, base - height - 9f * dp), 1.6f * dp)
        drawCircle(GoldBright.copy(alpha = 0.8f * a), 2.2f * dp, Offset(cx, base - height - 11f * dp))
    }

    fun minaret(cx: Float, height: Float, width: Float) {
        val top = base - height
        val p = Path().apply {
            moveTo(cx - width / 2f, base)
            lineTo(cx - width * 0.34f, top + height * 0.22f)
            lineTo(cx + width * 0.34f, top + height * 0.22f)
            lineTo(cx + width / 2f, base)
            close()
        }
        drawPath(p, fill)
        drawPath(p, rim, style = Stroke(1f * dp))
        // Balcony + spire.
        drawRoundRect(
            fill,
            topLeft = Offset(cx - width * 0.62f, top + height * 0.20f),
            size = Size(width * 1.24f, 5f * dp),
            cornerRadius = CornerRadius(2f * dp)
        )
        val spire = Path().apply {
            moveTo(cx - width * 0.42f, top + height * 0.20f)
            quadraticTo(cx, top - height * 0.06f, cx + width * 0.42f, top + height * 0.20f)
            close()
        }
        drawPath(spire, fill)
        drawLine(rim, Offset(cx, top - height * 0.04f), Offset(cx, top - height * 0.13f), 1.4f * dp)
        // Lit windows.
        for (i in 0 until 3) {
            drawCircle(
                GoldBright.copy(alpha = 0.75f * a), 1.7f * dp,
                Offset(cx, base - height * (0.30f + i * 0.18f))
            )
        }
    }

    // Arched lit windows along the mosque base.
    for (i in -3..3) {
        val wx = g.cx + i * g.w * 0.075f
        val win = Path().apply {
            moveTo(wx - 4f * dp, base - 2f * dp)
            lineTo(wx - 4f * dp, base - 13f * dp)
            quadraticTo(wx, base - 19f * dp, wx + 4f * dp, base - 13f * dp)
            lineTo(wx + 4f * dp, base - 2f * dp)
            close()
        }
        drawPath(win, GoldBright.copy(alpha = 0.55f * a))
    }
    // Ground line of the silhouette.
    drawRect(fill, topLeft = Offset(g.w * 0.16f, base - 4f * dp), size = Size(g.w * 0.68f, 5f * dp))
    dome(g.cx, g.w * 0.34f, g.h * 0.082f)
    dome(g.cx - g.w * 0.245f, g.w * 0.15f, g.h * 0.045f)
    dome(g.cx + g.w * 0.245f, g.w * 0.15f, g.h * 0.045f)
    minaret(g.cx - g.w * 0.165f, g.h * 0.135f, 15f * dp)
    minaret(g.cx + g.w * 0.165f, g.h * 0.135f, 15f * dp)
    minaret(g.cx - g.w * 0.335f, g.h * 0.095f, 12f * dp)
    minaret(g.cx + g.w * 0.335f, g.h * 0.095f, 12f * dp)
}

private fun DrawScope.drawLantern(g: SplashGeom, x: Float, swayPhase: Float) {
    val dp = 1.dp.toPx()
    val a = g.scene
    val chainTop = g.h * 0.055f
    val sway = sin(g.t * 4.5f + swayPhase) * 1.6f
    withTransform({ rotate(sway, Offset(x, chainTop)) }) {
        val top = g.h * 0.150f
        val bodyW = min(g.w * 0.115f, 46f * dp)
        val bodyH = bodyW * 1.55f
        // Chain.
        var y = chainTop
        while (y < top) {
            drawCircle(GoldMid.copy(alpha = 0.8f * a), 1.5f * dp, Offset(x, y))
            y += 6f * dp
        }
        // Warm halo.
        val center = Offset(x, top + bodyH * 0.55f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(GoldBright.copy(alpha = 0.38f * a), Color.Transparent),
                center = center, radius = bodyW * 1.7f
            ),
            radius = bodyW * 1.7f, center = center
        )
        // Cap + finial.
        val cap = Path().apply {
            moveTo(x - bodyW * 0.30f, top + 8f * dp)
            quadraticTo(x, top - 10f * dp, x + bodyW * 0.30f, top + 8f * dp)
            close()
        }
        drawPath(cap, GoldDeep.copy(alpha = a))
        drawCircle(GoldBright.copy(alpha = a), 3f * dp, Offset(x, top - 8f * dp))
        // Glass body (tapered).
        val body = Path().apply {
            moveTo(x - bodyW * 0.42f, top + 10f * dp)
            lineTo(x + bodyW * 0.42f, top + 10f * dp)
            lineTo(x + bodyW * 0.50f, top + bodyH * 0.78f)
            quadraticTo(x, top + bodyH * 0.92f, x - bodyW * 0.50f, top + bodyH * 0.78f)
            close()
        }
        drawPath(
            body,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFE9A8), Color(0xFFF2B84B), Color(0xFF9A6414)),
                startY = top, endY = top + bodyH
            ),
            alpha = a
        )
        drawPath(body, GoldDeep.copy(alpha = a), style = Stroke(2f * dp))
        // Frame bars + flame.
        for (fx in listOf(-0.28f, 0f, 0.28f)) {
            drawLine(
                GoldDeep.copy(alpha = 0.85f * a),
                Offset(x + bodyW * fx, top + 11f * dp),
                Offset(x + bodyW * fx * 1.15f, top + bodyH * 0.80f),
                strokeWidth = 1.6f * dp
            )
        }
        drawCircle(Color.White.copy(alpha = 0.9f * a), bodyW * 0.13f, center)
        val tip = Path().apply {
            moveTo(x - 5f * dp, top + bodyH * 0.86f)
            lineTo(x + 5f * dp, top + bodyH * 0.86f)
            lineTo(x, top + bodyH * 1.08f)
            close()
        }
        drawPath(tip, GoldDeep.copy(alpha = a))
    }
}

private fun DrawScope.drawFoliage(g: SplashGeom, left: Boolean) {
    val dp = 1.dp.toPx()
    val rng = Random(if (left) 7 else 13)
    repeat(16) {
        val fx = rng.nextFloat()
        val fy = rng.nextFloat()
        val x = if (left) fx * g.w * 0.13f else g.w - fx * g.w * 0.13f
        val y = g.h * (0.78f + fy * 0.20f)
        val leafW = (16f + rng.nextFloat() * 22f) * dp
        val leafH = leafW * 0.42f
        val angle = (if (left) -1f else 1f) * (18f + rng.nextFloat() * 42f)
        withTransform({ rotate(angle, Offset(x, y)) }) {
            drawOval(
                color = Color(0xFF14532D).copy(alpha = 0.55f * g.scene),
                topLeft = Offset(x - leafW / 2f, y - leafH / 2f),
                size = Size(leafW, leafH)
            )
            drawLine(
                EmeraldGlow.copy(alpha = 0.5f * g.scene),
                Offset(x - leafW / 2f, y), Offset(x + leafW / 2f, y),
                strokeWidth = 1f * dp
            )
        }
    }
}

// ------------------------------------------------------------------- light

private fun DrawScope.drawLightLayer(t: Float) {
    val dp = 1.dp.toPx()
    val g = SplashGeom(size.width, size.height, t, dp)
    if (g.glow <= 0f) return
    val src = Offset(g.cx, g.spineY - g.pageH * 0.42f)

    // Core glow expanding from the mushaf centre.
    val radius = size.minDimension * (0.16f + 0.95f * g.glow)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.38f * g.glow),
                GoldBright.copy(alpha = 0.26f * g.glow),
                GoldMid.copy(alpha = 0.16f * g.glow),
                Color.Transparent
            ),
            center = src, radius = radius
        ),
        radius = radius, center = src
    )

    // Volumetric rays fanning upward toward the name.
    val rayCount = 9
    for (i in 0 until rayCount) {
        val frac = (i - (rayCount - 1) / 2f) / ((rayCount - 1) / 2f)
        val topX = g.cx + frac * size.width * 0.40f * (0.35f + 0.65f * g.glow)
        val topY = src.y - size.height * (0.30f + 0.16f * g.glow) * (1f - abs(frac) * 0.35f)
        val halfW = (10f + (1f - abs(frac)) * 20f) * dp
        val ray = Path().apply {
            moveTo(src.x + frac * 10f * dp, src.y)
            lineTo(topX - halfW, topY)
            lineTo(topX + halfW, topY)
            close()
        }
        drawPath(
            ray,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    GoldBright.copy(alpha = 0.13f * g.glow),
                    GoldBright.copy(alpha = 0.20f * g.glow)
                ),
                startY = topY, endY = src.y
            )
        )
    }

    // Swirling light trails rising around the name (reference motif).
    for (side in listOf(-1f, 1f)) {
        for (k in 0 until 3) {
            val spread = (0.16f + k * 0.075f) * size.width * (0.4f + 0.6f * g.glow)
            val trail = Path().apply {
                moveTo(src.x, src.y)
                cubicTo(
                    src.x + side * spread * 0.9f, src.y - size.height * 0.10f,
                    src.x + side * spread * 1.25f, src.y - size.height * (0.20f + k * 0.035f),
                    src.x + side * spread * 0.55f, src.y - size.height * (0.30f + k * 0.045f)
                )
            }
            drawPath(
                trail,
                color = GoldBright.copy(alpha = (0.34f - k * 0.08f) * g.glow),
                style = Stroke(width = (2.4f - k * 0.5f) * dp, cap = StrokeCap.Round)
            )
        }
    }
}

private data class SplashParticle(
    val angle: Float, val dist: Float, val speed: Float,
    val radiusDp: Float, val phase: Float
)

private fun DrawScope.drawParticlesLayer(t: Float) {
    val dp = 1.dp.toPx()
    val g = SplashGeom(size.width, size.height, t, dp)
    if (g.glow <= 0f) return
    val src = Offset(g.cx, g.spineY - g.pageH * 0.42f)
    val rng = Random(786)
    val particles = List(30) {
        SplashParticle(
            angle = (-90f + (rng.nextFloat() - 0.5f) * 150f) * (PI.toFloat() / 180f),
            dist = 0.18f + rng.nextFloat() * 0.55f,
            speed = 0.6f + rng.nextFloat() * 0.8f,
            radiusDp = 1.4f + rng.nextFloat() * 2.8f,
            phase = rng.nextFloat() * 6.28f
        )
    }
    particles.forEach { p ->
        val travel = (g.glow * p.speed).coerceIn(0f, 1f)
        val d = travel * p.dist * size.height
        val sway = sin(t * 7f + p.phase) * 8f * dp
        val pos = Offset(
            src.x + cos(p.angle) * d + sway,
            src.y + sin(p.angle) * d
        )
        val twinkle = 0.45f + 0.55f * abs(sin(t * 9f + p.phase))
        val alpha = (1f - travel * 0.75f) * twinkle * g.glow
        val r = p.radiusDp * dp
        drawCircle(GoldBright.copy(alpha = alpha * 0.30f), r * 2.4f, pos)
        drawCircle(GoldBright.copy(alpha = alpha), r, pos)
        // Tiny four-point sparkle on the larger particles.
        if (p.radiusDp > 3.2f) {
            val s = r * 3.2f
            drawLine(GoldBright.copy(alpha = alpha * 0.8f), Offset(pos.x - s, pos.y), Offset(pos.x + s, pos.y), 1.1f * dp, StrokeCap.Round)
            drawLine(GoldBright.copy(alpha = alpha * 0.8f), Offset(pos.x, pos.y - s), Offset(pos.x, pos.y + s), 1.1f * dp, StrokeCap.Round)
        }
    }
}

// ------------------------------------------------------------------ mushaf

private fun DrawScope.pagePath(
    g: SplashGeom, side: Float, inset: Float, lift: Float
): Path {
    val outerX = g.cx + side * (g.pageW - inset)
    val innerTopY = g.spineY - g.pageH * 0.94f + inset * 0.4f
    val outerTopY = g.spineY - g.pageH * (0.74f + 0.10f * g.open) + inset * 0.4f - lift
    val outerBotY = g.spineY - g.pageH * 0.06f - inset * 0.2f
    return Path().apply {
        moveTo(g.cx, g.spineY - inset * 0.2f)
        quadraticTo(
            g.cx + side * g.pageW * 0.48f, g.spineY - g.pageH * 0.22f,
            outerX, outerBotY
        )
        lineTo(outerX - side * g.pageW * 0.06f, outerTopY)
        quadraticTo(
            g.cx + side * g.pageW * 0.46f, innerTopY - g.pageH * 0.10f,
            g.cx, innerTopY
        )
        close()
    }
}

private fun DrawScope.drawMushafLayer(t: Float) {
    val dp = 1.dp.toPx()
    val g = SplashGeom(size.width, size.height, t, dp)
    if (g.appear <= 0f) return
    val a = g.appear
    val cx = g.cx
    val spineY = g.spineY
    val pageW = g.pageW
    val pageH = g.pageH

    // Reflective emerald floor glow under the rehal.
    val floorY = spineY + pageH * 1.18f
    drawOval(
        brush = Brush.radialGradient(
            listOf(
                GoldBright.copy(alpha = (0.16f + 0.30f * g.glow) * a),
                Color.Transparent
            ),
            center = Offset(cx, floorY), radius = pageW * 1.5f
        ),
        topLeft = Offset(cx - pageW * 1.5f, floorY - pageH * 0.30f),
        size = Size(pageW * 3f, pageH * 0.60f)
    )

    drawRehal(g, a)

    // Hard emerald covers under the page blocks (slightly larger).
    for (side in listOf(-1f, 1f)) {
        val cover = pagePath(g, side, inset = -7f * dp, lift = 0f)
        drawPath(
            cover,
            brush = Brush.linearGradient(
                listOf(Color(0xFF0E5A47), Color(0xFF06382A)),
                start = Offset(cx, spineY - pageH),
                end = Offset(cx + side * pageW, spineY)
            ),
            alpha = a
        )
        drawPath(cover, GoldMid.copy(alpha = 0.9f * a), style = Stroke(1.5f * dp))
    }

    // Page-block thickness: stacked leaves at each outer edge.
    for (side in listOf(-1f, 1f)) {
        for (k in 3 downTo 1) {
            val leaf = pagePath(g, side, inset = k * 2.6f * dp, lift = -k * 1.6f * dp)
            drawPath(leaf, CreamShade.copy(alpha = (0.55f + 0.12f * k) * a))
        }
    }

    // Page-block thickness along the bottom edge (layered leaves).
    if (g.open > 0.25f) {
        for (side in listOf(-1f, 1f)) {
            val thick = Path().apply {
                moveTo(cx, spineY)
                quadraticTo(
                    cx + side * pageW * 0.48f, spineY - pageH * 0.20f,
                    cx + side * pageW, spineY - pageH * 0.06f
                )
                lineTo(cx + side * pageW * 0.99f, spineY + pageH * 0.055f)
                quadraticTo(
                    cx + side * pageW * 0.48f, spineY - pageH * 0.06f,
                    cx, spineY + pageH * 0.10f
                )
                close()
            }
            drawPath(thick, CreamShade.copy(alpha = 0.9f * a * smooth(t, 0.25f, 0.5f)))
            drawPath(thick, GoldDeep.copy(alpha = 0.7f * a), style = Stroke(1.2f * dp))
        }
    }

    // Main open pages; width/perspective follows the opening progress:
    // pages start folded toward the spine and flatten as open -> 1.
    val fold = 1f - g.open
    for (side in listOf(-1f, 1f)) {
        val page = Path().apply {
            val outerX = cx + side * pageW * (1f - fold * 0.82f)
            val outerTopY = spineY - pageH * (0.84f - fold * 0.30f)
            val outerBotY = spineY - pageH * (0.06f + fold * 0.55f)
            moveTo(cx, spineY)
            quadraticTo(cx + side * pageW * (0.45f - fold * 0.36f), spineY - pageH * 0.20f, outerX, outerBotY)
            lineTo(outerX - side * pageW * 0.05f, outerTopY)
            quadraticTo(
                cx + side * pageW * (0.44f - fold * 0.34f), spineY - pageH * 1.02f,
                cx, spineY - pageH * 0.94f
            )
            close()
        }
        drawPath(
            page,
            brush = Brush.linearGradient(
                if (side < 0) listOf(Cream, CreamShade) else listOf(CreamShade, Cream),
                start = Offset(cx + side * pageW, spineY - pageH),
                end = Offset(cx, spineY)
            ),
            alpha = a * smooth(t, 0.20f, 0.42f)
        )
        drawPath(page, GoldMid.copy(alpha = a * smooth(t, 0.20f, 0.42f)), style = Stroke(2f * dp))
        // Inner gilt frame.
        if (g.open > 0.35f) {
            val frame = pagePath(g, side, inset = 11f * dp, lift = 0f)
            drawPath(
                frame,
                GoldDeep.copy(alpha = 0.65f * a * smooth(t, 0.35f, 0.6f)),
                style = Stroke(1.2f * dp)
            )
        }
    }

    // Turning page: sweeps right -> centre (lifted, narrow) -> left
    // while the mushaf opens, shaded by its angle. Independent layer.
    val turn = smooth(t, 0.26f, 0.60f)
    if (turn > 0.01f && turn < 0.99f) {
        val angle = turn * PI.toFloat()
        val outerX = cx + cos(angle) * pageW * 0.97f
        val lift = sin(angle) * pageH * 0.42f
        val shade = 0.72f + 0.28f * abs(cos(angle))
        val turning = Path().apply {
            moveTo(cx, spineY)
            quadraticTo(
                cx + cos(angle) * pageW * 0.45f, spineY - pageH * 0.20f - lift * 0.4f,
                outerX, spineY - pageH * 0.06f - lift * 0.55f
            )
            lineTo(outerX, spineY - pageH * 0.80f - lift)
            quadraticTo(
                cx + cos(angle) * pageW * 0.44f, spineY - pageH * 1.02f - lift * 0.6f,
                cx, spineY - pageH * 0.94f
            )
            close()
        }
        drawPath(
            turning,
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFFFFF6DE).copy(alpha = a),
                    CreamShade.copy(alpha = a)
                ),
                start = Offset(outerX, spineY - pageH),
                end = Offset(cx, spineY)
            ),
            alpha = a * shade * sin(angle).coerceAtLeast(0.25f)
        )
        drawPath(turning, GoldMid.copy(alpha = 0.8f * a), style = Stroke(1.6f * dp))
    }

    // Closed front cover swinging away around the spine (perspective:
    // projected width shrinks as it rotates open, then it is gone).
    if (g.open < 0.92f) {
        val proj = cos(g.open * 1.85f).coerceAtLeast(0f)
        val coverW = pageW * 1.02f * proj
        val coverAlpha = a * (1f - smooth(t, 0.30f, 0.48f))
        if (coverW > 2f * dp && coverAlpha > 0f) {
            val topY = spineY - pageH * 1.04f
            val cover = Path().apply {
                moveTo(cx, spineY + 4f * dp)
                lineTo(cx + coverW, spineY - pageH * 0.10f)
                lineTo(cx + coverW * 0.94f, topY + pageH * 0.16f * g.open)
                lineTo(cx, topY)
                close()
            }
            drawPath(
                cover,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF0E5A47), Color(0xFF06382A)),
                    start = Offset(cx, topY), end = Offset(cx + coverW, spineY)
                ),
                alpha = coverAlpha
            )
            drawPath(cover, GoldMid.copy(alpha = coverAlpha), style = Stroke(1.8f * dp))
            // Gold medallion on the closed cover.
            if (proj > 0.45f) {
                val mx = cx + coverW * 0.52f
                val my = spineY - pageH * 0.52f
                val r = pageH * 0.20f * proj
                drawCircle(GoldMid.copy(alpha = coverAlpha), r, Offset(mx, my), style = Stroke(2f * dp))
                drawCircle(GoldBright.copy(alpha = coverAlpha), r * 0.38f, Offset(mx, my))
            }
        }
    }

    // Printed lines + ayah markers fade in as pages flatten.
    val inkAlpha = a * smooth(t, 0.38f, 0.62f)
    if (inkAlpha > 0f) {
        val ink = Color(0xFF4A3B22).copy(alpha = 0.55f * inkAlpha)
        for (row in 0 until 7) {
            val fy = spineY - pageH * (0.80f - row * 0.105f)
            val inset = pageW * (0.16f + row * 0.010f)
            for (side in listOf(-1f, 1f)) {
                val line = Path().apply {
                    moveTo(cx + side * 12f * dp, fy)
                    quadraticTo(
                        cx + side * pageW * 0.5f, fy - pageH * 0.09f,
                        cx + side * (pageW - inset), fy - pageH * 0.03f
                    )
                }
                drawPath(line, ink, style = Stroke(2.1f * dp, cap = StrokeCap.Round))
            }
        }
        listOf(-0.62f to 0.62f, -0.30f to 0.40f, 0.34f to 0.66f, 0.66f to 0.36f)
            .forEach { (fx, fy) ->
                val c = Offset(cx + pageW * fx, spineY - pageH * fy)
                drawCircle(GoldMid.copy(alpha = inkAlpha), 3.4f * dp, c)
                drawCircle(Color(0xFF0B4A38).copy(alpha = inkAlpha), 1.5f * dp, c)
            }
    }

    // Spine + central light point with starburst.
    drawLine(
        GoldBright.copy(alpha = a),
        Offset(cx, spineY - pageH * 0.94f), Offset(cx, spineY + 4f * dp),
        strokeWidth = 2.6f * dp, cap = StrokeCap.Round
    )
    if (g.glow > 0f) {
        val src = Offset(cx, spineY - pageH * 0.42f)
        val burst = pageH * (0.35f + 0.75f * g.glow)
        drawCircle(Color.White.copy(alpha = 0.85f * g.glow * a), 5f * dp, src)
        drawLine(
            GoldBright.copy(alpha = 0.8f * g.glow * a),
            Offset(src.x, src.y - burst), Offset(src.x, src.y + burst * 0.35f),
            strokeWidth = 2.4f * dp, cap = StrokeCap.Round
        )
        drawLine(
            GoldBright.copy(alpha = 0.55f * g.glow * a),
            Offset(src.x - burst * 0.55f, src.y), Offset(src.x + burst * 0.55f, src.y),
            strokeWidth = 1.8f * dp, cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRehal(g: SplashGeom, a: Float) {
    val dp = 1.dp.toPx()
    val cx = g.cx
    val topY = g.spineY + g.pageH * 0.10f
    val footY = g.spineY + g.pageH * 1.12f
    val halfTop = g.pageW * 0.78f
    val halfFoot = g.pageW * 0.88f
    val plankW = 23f * dp

    fun plank(fromX: Float, toX: Float, dark: Boolean) {
        val dir = if (toX > fromX) 1f else -1f
        val p = Path().apply {
            moveTo(fromX, topY)
            lineTo(toX, footY)
            lineTo(toX + dir * plankW, footY)
            lineTo(fromX + dir * plankW, topY)
            close()
        }
        drawPath(
            p,
            brush = Brush.linearGradient(
                if (dark) listOf(Color(0xFF5A3410), Color(0xFF3A2008))
                else listOf(Color(0xFF8A5522), Color(0xFF5A3410)),
                start = Offset(fromX, topY), end = Offset(toX, footY)
            ),
            alpha = a
        )
        drawPath(p, GoldDeep.copy(alpha = 0.75f * a), style = Stroke(1.4f * dp))
        // Carved gold inlay dots along the plank.
        for (i in 1..4) {
            val f = i / 5f
            drawCircle(
                GoldMid.copy(alpha = 0.8f * a), 2f * dp,
                Offset(
                    lerp(fromX, toX, f) + dir * plankW / 2f,
                    lerp(topY, footY, f)
                )
            )
        }
    }
    plank(cx + halfTop, cx - halfFoot, dark = true)
    plank(cx - halfTop, cx + halfFoot, dark = false)
    // Cross pivot medallion + feet.
    val pivotY = (topY + footY) / 2f
    drawCircle(GoldMid.copy(alpha = a), 6f * dp, Offset(cx, pivotY))
    drawCircle(Color(0xFF3A2008).copy(alpha = a), 2.6f * dp, Offset(cx, pivotY))
    drawLine(
        Color(0xFF5A3410).copy(alpha = a),
        Offset(cx - halfFoot - 6f * dp, footY + 3f * dp),
        Offset(cx + halfFoot + plankW + 6f * dp, footY + 3f * dp),
        strokeWidth = 6f * dp, cap = StrokeCap.Round
    )
}

// -------------------------------------------------------------------- name

@Composable
private fun SplashNameLayer(isArabicUi: Boolean, progress: () -> Float) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val narrow = maxWidth < 340.dp
        val arabicSize = if (isArabicUi) (if (narrow) 46.sp else 56.sp)
        else (if (narrow) 34.sp else 40.sp)
        val latinSize = if (isArabicUi) (if (narrow) 21.sp else 24.sp)
        else (if (narrow) 32.sp else 38.sp)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = maxHeight * 0.312f, start = 24.dp, end = 24.dp)
                .drawBehind {
                    val reveal = smooth(progress(), 0.60f, 0.87f)
                    if (reveal > 0f) {
                        // Golden illumination bloom behind the name.
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldBright.copy(alpha = 0.20f * reveal),
                                    GoldMid.copy(alpha = 0.10f * reveal),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.width * 0.62f
                            ),
                            radius = size.width * 0.62f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                        // Soft light sweep crossing the name as it appears.
                        val sweepX = size.width * (reveal * 1.5f - 0.25f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldBright.copy(alpha = 0.16f * reveal),
                                    Color.Transparent
                                ),
                                center = Offset(sweepX, size.height / 2f),
                                radius = size.width * 0.30f
                            ),
                            radius = size.width * 0.30f,
                            center = Offset(sweepX, size.height / 2f)
                        )
                    }
                }
                .graphicsLayer {
                    val reveal = smooth(progress(), 0.60f, 0.87f)
                    alpha = reveal
                    val s = 0.92f + 0.08f * reveal
                    scaleX = s
                    scaleY = s
                    translationY = (1f - reveal) * 14.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Small arch + dome ornament above the name (reference motif).
            Canvas(Modifier.width(118.dp).height(30.dp)) {
                val dp = 1.dp.toPx()
                val cx = size.width / 2f
                val base = size.height - 2f * dp
                val dome = Path().apply {
                    moveTo(cx - 13f * dp, base)
                    cubicTo(cx - 13f * dp, base - 13f * dp, cx - 4f * dp, base - 17f * dp, cx, base - 17f * dp)
                    cubicTo(cx + 4f * dp, base - 17f * dp, cx + 13f * dp, base - 13f * dp, cx + 13f * dp, base)
                    close()
                }
                drawPath(dome, GoldMid)
                for (side in listOf(-1f, 1f)) {
                    val mx = cx + side * 24f * dp
                    drawLine(GoldMid, Offset(mx, base), Offset(mx, base - 15f * dp), 2.4f * dp, StrokeCap.Round)
                    drawCircle(GoldBright, 2.4f * dp, Offset(mx, base - 17f * dp))
                }
            }
            val glowShadow = Shadow(
                color = GoldBright.copy(alpha = 0.85f),
                offset = Offset(0f, 0f),
                blurRadius = 26f
            )
            if (isArabicUi) {
                Text(
                    text = "نور القرآن",
                    fontFamily = AmiriFontFamily,
                    fontSize = arabicSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF0C75E),
                    style = TextStyle(shadow = glowShadow)
                )
                FramedLatinName("Noor Quran", latinSize)
            } else {
                Text(
                    text = "Noor Quran",
                    fontFamily = CairoFontFamily,
                    fontSize = latinSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF0C75E),
                    style = TextStyle(shadow = glowShadow)
                )
                Text(
                    text = "نور القرآن",
                    fontFamily = AmiriFontFamily,
                    fontSize = arabicSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF0C75E),
                    style = TextStyle(shadow = glowShadow)
                )
            }
            Text(
                text = "نور يهدي .. وهدى لا ينتهي",
                fontFamily = CairoFontFamily,
                fontSize = if (narrow) 14.sp else 16.sp,
                color = Color(0xFFF3E3B3),
                style = TextStyle(
                    shadow = Shadow(GoldMid.copy(alpha = 0.7f), Offset.Zero, 14f)
                )
            )
            // Ornamental divider with centre diamond.
            Canvas(Modifier.width(150.dp).height(12.dp)) {
                val dp = 1.dp.toPx()
                val cy = size.height / 2f
                val cx = size.width / 2f
                drawLine(GoldMid, Offset(0f, cy), Offset(cx - 12f * dp, cy), 1.4f * dp, StrokeCap.Round)
                drawLine(GoldMid, Offset(cx + 12f * dp, cy), Offset(size.width, cy), 1.4f * dp, StrokeCap.Round)
                val r = 5f * dp
                val diamond = Path().apply {
                    moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
                }
                drawPath(diamond, GoldBright, style = Stroke(1.4f * dp))
                drawCircle(GoldBright, 1.8f * dp, Offset(cx, cy))
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun FramedLatinName(text: String, fontSize: androidx.compose.ui.unit.TextUnit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(Modifier.width(44.dp).height(10.dp)) {
            val dp = 1.dp.toPx()
            drawLine(
                GoldMid, Offset(0f, size.height / 2f),
                Offset(size.width, size.height / 2f), 1.4f * dp, StrokeCap.Round
            )
            drawCircle(GoldBright, 2.2f * dp, Offset(2f * dp, size.height / 2f))
        }
        Box(
            modifier = Modifier
                .border(1.4.dp, GoldMid, RoundedCornerShape(9.dp))
                .background(Color(0xFF06231A).copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            Text(
                text = text,
                fontFamily = CairoFontFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF3E3B3),
                style = TextStyle(
                    shadow = Shadow(GoldBright.copy(alpha = 0.8f), Offset.Zero, 18f)
                )
            )
        }
        Canvas(Modifier.width(44.dp).height(10.dp)) {
            val dp = 1.dp.toPx()
            drawLine(
                GoldMid, Offset(0f, size.height / 2f),
                Offset(size.width, size.height / 2f), 1.4f * dp, StrokeCap.Round
            )
            drawCircle(GoldBright, 2.2f * dp, Offset(size.width - 2f * dp, size.height / 2f))
        }
    }
}
