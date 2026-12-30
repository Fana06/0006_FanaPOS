package com.fana06.fanapos.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Palette — Fresh Emerald-Mint + Clean Neutral Sheet (DESIGN.md)
// EmeraldPrimary (#00875A) & EmeraldDark (#047857) chosen for >= 4.5:1 WCAG AA contrast with white text
val EmeraldPrimary = Color(0xFF00875A)
val EmeraldDark = Color(0xFF047857)
val EmeraldBright = Color(0xFF00A878)
val EmeraldContainer = Color(0xFFECFDF5)
val MintInk = Color(0xFFA7F3D0)
val TealSecondary = Color(0xFF0284C7)
val TealContainer = Color(0xFFF0F9FF)

// Semantic Status Palette (functional state only)
val SuccessGreen = Color(0xFF10B981)
val SuccessContainer = Color(0xFFECFDF5)
val AmberAccent = Color(0xFFD97706)
val AmberContainer = Color(0xFFFFFBEB)
val RoseError = Color(0xFFEF4444)
val RoseContainer = Color(0xFFFEF2F2)
val InfoBlue = Color(0xFF0284C7)
val InfoContainer = Color(0xFFF0F9FF)

// Neutral & Surface Hierarchy
val SlateBackground = Color(0xFFF7F9FB)
val SlateSurface = Color(0xFFFFFFFF)
val SlateSurfaceSubtle = Color(0xFFF1F5F9)
val SlateOutline = Color(0xFFEAEFF4)
val SlateText = Color(0xFF111827)
val SlateMuted = Color(0xFF64748B)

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
    val outlineSubtle: Color = SlateOutline,
    val heroStart: Color = EmeraldPrimary,
    val heroEnd: Color = EmeraldDark
)

val LocalFanaSemanticColors = staticCompositionLocalOf { FanaSemanticColors() }
