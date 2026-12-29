package com.fana06.fanapos.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Palette
val EmeraldPrimary = Color(0xFF0F766E)
val EmeraldDark = Color(0xFF115E59)
val EmeraldContainer = Color(0xFFCCFBF1)
val TealSecondary = Color(0xFF0369A1)
val TealContainer = Color(0xFFE0F2FE)

// Semantic Status Palette
val SuccessGreen = Color(0xFF15803D)
val SuccessContainer = Color(0xFFDCFCE7)
val AmberAccent = Color(0xFFB45309)
val AmberContainer = Color(0xFFFEF3C7)
val RoseError = Color(0xFFB91C1C)
val RoseContainer = Color(0xFFFEE2E2)
val InfoBlue = Color(0xFF0369A1)
val InfoContainer = Color(0xFFE0F2FE)

// Neutral & Surface Hierarchy
val SlateBackground = Color(0xFFF4F7FA)
val SlateSurface = Color(0xFFFFFFFF)
val SlateSurfaceSubtle = Color(0xFFEEF2F6)
val SlateOutline = Color(0xFFE2E8F0)
val SlateText = Color(0xFF0F172A)
val SlateMuted = Color(0xFF475569)

@Immutable
data class FanaSemanticColors(
    val success: Color = SuccessGreen,
    val onSuccess: Color = Color.White,
    val successContainer: Color = SuccessContainer,
    val warning: Color = AmberAccent,
    val onWarning: Color = Color.White,
    val warningContainer: Color = AmberContainer,
    val danger: Color = RoseError,
    val onDanger: Color = Color.White,
    val dangerContainer: Color = RoseContainer,
    val info: Color = InfoBlue,
    val onInfo: Color = Color.White,
    val infoContainer: Color = InfoContainer,
    val surfaceSubtle: Color = SlateSurfaceSubtle,
    val outlineSubtle: Color = SlateOutline
)

val LocalFanaSemanticColors = staticCompositionLocalOf { FanaSemanticColors() }
