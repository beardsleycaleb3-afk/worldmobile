package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BentoLightColorScheme = lightColorScheme(
    primary = BentoPrimary,
    onPrimary = BentoOnPrimary,
    primaryContainer = BentoPrimaryContainer,
    onPrimaryContainer = BentoOnPrimaryContainer,
    secondary = BentoDarkSurface,
    onSecondary = Color.White,
    secondaryContainer = BentoSurfaceVariant,
    onSecondaryContainer = BentoDarkSurface,
    background = BentoBackground,
    onBackground = BentoDarkSurface,
    surface = BentoSurface,
    onSurface = BentoDarkSurface,
    surfaceVariant = BentoSurfaceVariant,
    onSurfaceVariant = Color(0xFF64748B),
    outline = BentoOutline,
    outlineVariant = BentoBorder
)

private val BentoDarkColorScheme = darkColorScheme(
    primary = BentoPrimaryContainer,
    onPrimary = BentoOnPrimaryContainer,
    primaryContainer = BentoPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = BentoPrimaryContainer,
    onSecondary = BentoDarkSurface,
    secondaryContainer = BentoDarkSurfaceVariant,
    onSecondaryContainer = Color(0xFFE2E8F0),
    background = BentoDarkSurface,
    onBackground = Color.White,
    surface = BentoDarkSurfaceVariant,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF334155)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent brand Bento styling
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BentoDarkColorScheme else BentoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
