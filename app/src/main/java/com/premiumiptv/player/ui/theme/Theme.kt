package com.premiumiptv.player.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Brand colors matching the reference screenshots
val AccentRed = Color(0xFFE53935)
val AccentRedDark = Color(0xFFB71C1C)
val DarkBackground = Color(0xFF0D0D0D)
val CardBackground = Color(0xFF1A1A1A)
val CardElevated = Color(0xFF252525)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB0B0B0)
val TextHint = Color(0xFF757575)
val FolderYellow = Color(0xFFFFC107)
val SuccessGreen = Color(0xFF4CAF50)

private val DarkColorScheme = darkColorScheme(
    primary = AccentRed,
    onPrimary = Color.White,
    primaryContainer = AccentRedDark,
    onPrimaryContainer = Color.White,
    secondary = AccentRed,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextSecondary,
    error = AccentRed,
    onError = Color.White
)

@Composable
fun PremiumIPTVTheme(
    darkTheme: Boolean = true, // Always dark for this app
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography(),
        content = content
    )
}
