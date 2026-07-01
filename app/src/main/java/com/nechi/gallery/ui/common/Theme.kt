package com.nechi.gallery.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF004880),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFB9C8DA),
    background = Color(0xFF0E1316),
    surface = Color(0xFF0E1316),
    surfaceVariant = Color(0xFF1A2228),
    onBackground = Color(0xFFE2E2E5),
    onSurface = Color(0xFFE2E2E5),
)

@Composable
fun GalleryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content,
    )
}
