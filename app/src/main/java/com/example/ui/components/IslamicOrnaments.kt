package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.QuranCatalog
import com.example.model.SurahMeta
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily

/**
 * Eight-pointed Rub el Hizb Islamic star badge drawn with Canvas for Surah/Ayah numbering.
 */
@Composable
fun RubElHizbBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    strokeColor: Color = MaterialTheme.colorScheme.secondary,
    fillColor: Color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = this.size.minDimension * 0.64f
            val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            val squareSize = androidx.compose.ui.geometry.Size(side, side)

            // First square
            drawRect(color = fillColor, topLeft = topLeft, size = squareSize)
            drawRect(color = strokeColor, topLeft = topLeft, size = squareSize, style = Stroke(width = 1.6.dp.toPx()))

            // Second square rotated 45 degrees
            rotate(degrees = 45f) {
                drawRect(color = fillColor, topLeft = topLeft, size = squareSize)
                drawRect(color = strokeColor, topLeft = topLeft, size = squareSize, style = Stroke(width = 1.6.dp.toPx()))
            }

            // Inner circle ring
            drawCircle(
                color = strokeColor.copy(alpha = 0.35f),
                radius = this.size.minDimension * 0.27f,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Text(
            text = numberText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (numberText.length >= 3) 10.sp else 12.sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Ornamental Surah Banner displayed at the top of a Surah in the Reader.
 */
@Composable
fun SurahOrnamentalBanner(
    surah: SurahMeta,
    isArabicUi: Boolean,
    showBismillah: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        container,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = secondary.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            // Subtle corner diamond accents
            val diamond = Path().apply {
                moveTo(12f, 0f)
                lineTo(24f, 12f)
                lineTo(12f, 24f)
                lineTo(0f, 12f)
                close()
            }
            drawPath(diamond, color = secondary.copy(alpha = 0.14f))
            drawCircle(
                color = primary.copy(alpha = 0.06f),
                radius = h * 0.6f,
                center = Offset(w * 0.92f, h * 0.25f)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "سُورَةُ ${surah.nameArabic}",
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${surah.nameEnglish} • ${surah.meaningEnglish}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "•",
                    color = secondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabicUi) {
                        "${QuranCatalog.toArabicDigits(surah.ayahCount)} آية"
                    } else {
                        "${surah.ayahCount} Ayahs"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = if (isArabicUi) CairoFontFamily else null,
                    color = primary
                )
            }

            if (showBismillah) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(1.dp)
                        .background(secondary.copy(alpha = 0.35f))
                )
                Spacer(modifier = Modifier.height(14.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
