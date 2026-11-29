package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = VibrantPrimaryContainer,
    onPrimaryContainer = VibrantOnPrimaryContainer,
    secondary = VibrantSecondaryContainer,
    surfaceVariant = Color(0xFF1E293B), // Slate dark surface
    background = Color(0xFF0F172A), // Modern off-black twilight indigo
    surface = Color(0xFF0F172A)
)

private val LightColorScheme = lightColorScheme(
    primary = VibrantPrimary,
    primaryContainer = VibrantPrimaryContainer,
    onPrimaryContainer = VibrantOnPrimaryContainer,
    secondaryContainer = VibrantSecondaryContainer,
    onSecondaryContainer = VibrantOnSecondaryContainer,
    background = VibrantBackground,
    surface = VibrantSurface,
    surfaceVariant = VibrantSurfaceVariant,
    onSurface = VibrantTextPrimary,
    onSurfaceVariant = VibrantTextSecondary,
    outlineVariant = VibrantBorder
)

private val OledColorScheme = darkColorScheme(
    primary = VibrantPrimaryContainer,
    onPrimaryContainer = VibrantOnPrimaryContainer,
    secondary = VibrantSecondaryContainer,
    background = OledBackground,
    surface = OledSurface,
    surfaceVariant = OledSurfaceVariant
)

@Composable
fun AppTheme(
    themeMode: Int = 1, // 1: Light, 2: Dark, 3: OLED
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        1 -> false
        2, 3 -> true
        else -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themeMode == 3 -> OledColorScheme
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
