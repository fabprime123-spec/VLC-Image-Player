package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColor: Color = Color(0xFFFA243C), // Default Apple Crimson Red
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = accentColor.copy(alpha = 0.7f),
            onSecondary = Color.White,
            background = Color(0xFF050505), // Pitch black immersive background
            surface = Color(0xFF121214), // Dark sleek obsidian surface card
            onBackground = Color(0xFFFAFAFA), // Crisp white text
            onSurface = Color(0xFFE5E5EA), // Premium high-contrast body text
            primaryContainer = accentColor.copy(alpha = 0.2f),
            onPrimaryContainer = accentColor
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = accentColor.copy(alpha = 0.8f),
            onSecondary = Color.White,
            background = Color(0xFFF2F2F7), // Soft grey background
            surface = Color(0xFFFFFFFF), // White cards
            onBackground = Color(0xFF1C1C1E),
            onSurface = Color(0xFF2C2C2E),
            primaryContainer = accentColor.copy(alpha = 0.1f),
            onPrimaryContainer = accentColor
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
