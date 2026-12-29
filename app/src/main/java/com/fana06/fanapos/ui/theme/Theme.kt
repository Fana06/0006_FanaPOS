package com.fana06.fanapos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    secondary = Color(0xFF38BDF8),
    tertiary = Color(0xFFFBBF24),
    error = Color(0xFFF87171)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDark,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealContainer,
    tertiary = AmberAccent,
    tertiaryContainer = AmberContainer,
    background = SlateBackground,
    surface = SlateSurface,
    surfaceVariant = SlateSurfaceSubtle,
    outline = SlateOutline,
    outlineVariant = SlateOutline,
    onBackground = SlateText,
    onSurface = SlateText,
    onSurfaceVariant = SlateMuted,
    error = RoseError,
    errorContainer = RoseContainer
)

object FanaTheme {
    val colors: FanaSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFanaSemanticColors.current

    val spacing: FanaSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalFanaSpacing.current
}

@Composable
fun FanaPOSTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = FanaSemanticColors()
    val spacing = FanaSpacing()

    CompositionLocalProvider(
        LocalFanaSemanticColors provides semanticColors,
        LocalFanaSpacing provides spacing
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
