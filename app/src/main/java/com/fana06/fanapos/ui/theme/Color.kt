package com.fana06.fanapos.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Palette — Emerald WCAG AA (>= 4.5:1 dengan teks putih) + permukaan netral bersih
val EmeraldPrimary = Color(0xFF00875A)
val EmeraldDark = Color(0xFF047857)
val EmeraldContainer = Color(0xFFECFDF5)
val MintInk = Color(0xFFD1FAE5)
val TealSecondary = Color(0xFF0369A1)
val TealContainer = Color(0xFFF0F9FF)

// Semantic Status Palette (rasio kontras >= 4.5:1 terhadap container dan putih)
val SuccessGreen = Color(0xFF047857)
val SuccessContainer = Color(0xFFECFDF5)
val AmberAccent = Color(0xFFB45309)
val AmberContainer = Color(0xFFFFFBEB)
val RoseError = Color(0xFFB91C1C)
val RoseContainer = Color(0xFFFEF2F2)
val InfoBlue = Color(0xFF0369A1)
val InfoContainer = Color(0xFFF0F9FF)
val CategoryPurple = Color(0xFF6D28D9)
val CategoryPurpleContainer = Color(0xFFF5F3FF)
val ReportCyan = Color(0xFF0E7490)
val ReportCyanContainer = Color(0xFFECFEFF)

// Neutral & Surface Hierarchy
val SlateBackground = Color(0xFFF7F9FB)
val SlateSurface = Color(0xFFFFFFFF)
val SlateSurfaceSubtle = Color(0xFFF1F5F9)
val SlateOutline = Color(0xFFE2E8F0)
val SlateText = Color(0xFF111827)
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
    val menuCategoryBg: Color = CategoryPurpleContainer,
    val menuCategoryFg: Color = CategoryPurple,
    val menuReportBg: Color = ReportCyanContainer,
    val menuReportFg: Color = ReportCyan,
    val surfaceSubtle: Color = SlateSurfaceSubtle,
    val outlineSubtle: Color = SlateOutline,
    val heroStart: Color = EmeraldPrimary,
    val heroEnd: Color = EmeraldDark,
    val onHero: Color = Color.White,
    val onHeroMuted: Color = Color(0xFFE6FFF5),
    val onHeroAccent: Color = MintInk,
    val heroDivider: Color = Color(0x38FFFFFF),
    val heroBadgeBg: Color = Color(0x2EFFFFFF)
)

val LocalFanaSemanticColors = staticCompositionLocalOf { FanaSemanticColors() }
