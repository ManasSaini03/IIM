package com.iim.productivity.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.iim.productivity.data.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3949AB),          // Focused Indigo
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E4FF),
    onPrimaryContainer = Color(0xFF0E1B6B),
    secondary = Color(0xFF00796B),        // Productive Teal
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC8F0EA),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFFD97706),         // Warm Amber accent
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF191C24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C24),
    surfaceVariant = Color(0xFFE8EAF2),
    onSurfaceVariant = Color(0xFF454854),
    outline = Color(0xFF757885)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9FA8FF),
    onPrimary = Color(0xFF142177),
    primaryContainer = Color(0xFF283593),
    onPrimaryContainer = Color(0xFFE0E4FF),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF005047),
    onSecondaryContainer = Color(0xFFC8F0EA),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF3E2600),
    background = Color(0xFF11131A),
    onBackground = Color(0xFFE3E5EE),
    surface = Color(0xFF181B24),
    onSurface = Color(0xFFE3E5EE),
    surfaceVariant = Color(0xFF252936),
    onSurfaceVariant = Color(0xFFC4C6D2),
    outline = Color(0xFF8E909C)
)

@Composable
fun IIMTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
