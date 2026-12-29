package com.fana06.fanapos.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Sistem jarak 4dp/8dp yang konsisten untuk hierarki visual,
 * keterbacaan segala usia, dan kenyamanan area jangkauan jempol (Thumb Zone).
 */
@Immutable
data class FanaSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val cardRadius: Dp = 16.dp,
    val pillRadius: Dp = 12.dp,
    val minTouchTarget: Dp = 48.dp,
    val primaryButtonHeight: Dp = 54.dp,
    val thumbBarBottomPadding: Dp = 96.dp
)

val LocalFanaSpacing = staticCompositionLocalOf { FanaSpacing() }
