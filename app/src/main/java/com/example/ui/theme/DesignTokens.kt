package com.example.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Shared design tokens for the emerald/gold identity. New and redesigned
 * surfaces use these instead of ad-hoc values so spacing, radii and touch
 * targets stay consistent in light, sepia and dark themes, RTL and LTR.
 */
object NoorSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val screenHorizontal = 16.dp
}

object NoorRadius {
    val small = 12.dp
    val medium = 16.dp
    val large = 24.dp
    val extraLarge = 28.dp
}

/** Minimum accessible touch target (Material guidance). */
val NoorMinTouchTarget = 48.dp
