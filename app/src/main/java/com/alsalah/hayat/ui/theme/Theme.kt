package com.alsalah.hayat.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MidnightBgTop = Color(0xFF061618)
val MidnightBgMid = Color(0xFF0A2428)
val MidnightBgBottom = Color(0xFF040E10)
val GlassSurface = Color(0x18FFFFFF)
val GlassBorder = Color(0x33FFFFFF)
val EmeraldAccent = Color(0xFF17C691)
val GoldAccent = Color(0xFFD4AF37)
val TextPrimary = Color(0xFFF4F7F6)
val TextSecondary = Color(0xFFB5C7C4)
val TextMuted = Color(0xFF7D9692)

private val AlSalahDarkScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = Color(0xFF041914),
    secondary = GoldAccent,
    onSecondary = Color(0xFF1A1402),
    background = MidnightBgTop,
    onBackground = TextPrimary,
    surface = Color(0xFF0B2124),
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF123035),
    onSurfaceVariant = TextSecondary
)

@Composable
fun AlSalahHayatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlSalahDarkScheme,
        content = content
    )
}
