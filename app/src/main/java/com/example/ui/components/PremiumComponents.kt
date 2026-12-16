package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AppSoundManager
import com.example.audio.LocalButtonSoundEnabled
import com.example.model.AccentStyle
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAccentStyle

enum class PremiumButtonStyle {
    EMERALD_PRIMARY,
    GOLD_HIGHLIGHT,
    OUTLINED_GLASS
}

/**
 * Modern gradient button with 16dp corners, subtle shadow/glow, centered icon + text,
 * and smooth 0.97 press scale animation.
 */
@Composable
fun PremiumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: PremiumButtonStyle = PremiumButtonStyle.EMERALD_PRIMARY,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "premium_btn_scale"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accentStyle = LocalAccentStyle.current
    val buttonSoundEnabled = LocalButtonSoundEnabled.current

    val gradientColors = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> if (enabled) {
            when (accentStyle) {
                AccentStyle.EMERALD -> listOf(Color(0xFF0E6B53), Color(0xFF148F77))
                AccentStyle.GOLD -> listOf(Color(0xFF8C6419), Color(0xFFC4922B))
                AccentStyle.TEAL -> listOf(Color(0xFF085E69), Color(0xFF0F8E9B))
            }
        } else {
            listOf(Color(0xFF28423B), Color(0xFF28423B))
        }

        PremiumButtonStyle.GOLD_HIGHLIGHT -> if (enabled) {
            listOf(Color(0xFFE7C77A), Color(0xFFB68A35))
        } else {
            listOf(Color(0xFF6B5A36), Color(0xFF56482B))
        }

        PremiumButtonStyle.OUTLINED_GLASS -> listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.85f),
            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        )
    }

    val contentColor = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> Color.White.copy(alpha = if (enabled) 1f else 0.6f)
        PremiumButtonStyle.GOLD_HIGHLIGHT -> Color(0xFF1A1304).copy(alpha = if (enabled) 1f else 0.6f)
        PremiumButtonStyle.OUTLINED_GLASS -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.5f)
    }

    val glowColor = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> when (accentStyle) {
            AccentStyle.EMERALD -> Color(0xFF16A085)
            AccentStyle.GOLD -> Color(0xFFC4922B)
            AccentStyle.TEAL -> Color(0xFF14B8C4)
        }
        PremiumButtonStyle.GOLD_HIGHLIGHT -> Color(0xFFDFB96B)
        PremiumButtonStyle.OUTLINED_GLASS -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
    }

    val borderStroke = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> BorderStroke(1.dp, Color(0x55FFFFFF))
        PremiumButtonStyle.GOLD_HIGHLIGHT -> BorderStroke(1.dp, Color(0x88FFF0C2))
        PremiumButtonStyle.OUTLINED_GLASS -> BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
    }

    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.45f),
                spotColor = glowColor.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(remember(gradientColors) { Brush.linearGradient(gradientColors) })
            .border(borderStroke, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                enabled = enabled && !isLoading,
                onClick = {
                    AppSoundManager.playButtonClick(buttonSoundEnabled)
                    onClick()
                }
            )
            .defaultMinSize(minHeight = 48.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Gold-bordered gradient card container with optional press scale animation.
 */
@Composable
fun PremiumGradientCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isHighlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val gradient = if (isHighlighted) {
        listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.65f else 0.78f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.35f else 0.45f)
        )
    } else {
        listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.68f else 0.52f)
        )
    }

    val borderColor = if (isHighlighted) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
    }

    val shape = RoundedCornerShape(20.dp)
    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (isHighlighted) 8.dp else 3.dp,
            shape = shape,
            ambientColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        )
        .clip(shape)
        .background(remember(gradient) { Brush.linearGradient(gradient) })
        .border(if (isHighlighted) 1.4.dp else 0.9.dp, borderColor, shape)

    val clickableModifier = if (onClick != null) {
        baseModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            onClick = onClick
        )
    } else {
        baseModifier
    }

    Column(
        modifier = clickableModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Section title with a small gold Islamic diamond ornament and Amiri/Cairo typography.
 */
@Composable
fun PremiumSectionHeader(
    title: String,
    isArabicUi: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val goldColor = MaterialTheme.colorScheme.secondary
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Gold 8-point / diamond ornament
            Canvas(modifier = Modifier.size(16.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.45f
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                drawPath(diamond, color = goldColor)
                drawCircle(
                    color = goldColor.copy(alpha = 0.32f),
                    radius = r * 1.15f,
                    center = Offset(cx, cy)
                )
            }
            Column(modifier = Modifier.clipToBounds()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = if (isArabicUi) AmiriFontFamily else CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

data class NavTabSpec<T>(
    val tab: T,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
)

/**
 * Floating rounded bottom navigation bar with translucent glass surface, gold pill active indicator,
 * muted inactive icons, and proper navigationBarsPadding for gesture/notch safety.
 */
@Composable
fun <T> FloatingQuranNavBar(
    items: List<NavTabSpec<T>>,
    selectedTab: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val containerBrush = remember(isDark) {
        Brush.linearGradient(
            colors = if (isDark) {
                listOf(Color(0xEE111E1A), Color(0xEE182B25))
            } else {
                listOf(Color(0xF2FDF9F0), Color(0xF2F2E9D6))
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(containerBrush)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.38f),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = item.tab == selectedTab
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) {
                            Color(0xFF1A1304)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        },
                        label = "nav_icon_tint"
                    )

                    val pillModifier = if (isSelected) {
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFE9CA7E), Color(0xFFB68A35))
                                )
                            )
                    } else {
                        Modifier.clip(RoundedCornerShape(20.dp))
                    }

                    val buttonSoundEnabled = LocalButtonSoundEnabled.current
                    Row(
                        modifier = Modifier
                            .then(if (isSelected) Modifier.weight(1.35f) else Modifier.weight(1f))
                            .then(pillModifier)
                            .clipToBounds()
                            .clickable {
                                AppSoundManager.playButtonClick(buttonSoundEnabled)
                                onSelect(item.tab)
                            }
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .testTag(item.testTag),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                            contentDescription = item.label,
                            tint = iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                        AnimatedVisibility(visible = isSelected) {
                            Row {
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = item.label,
                                    color = Color(0xFF1A1304),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
