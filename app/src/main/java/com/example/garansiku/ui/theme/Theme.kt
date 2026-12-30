package com.example.garansiku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Teal = Color(0xFF00695C)
private val TealDark = Color(0xFF004D40)
private val TealLight = Color(0xFFB2DFDB)
private val Surface = Color(0xFFF7FAF9)

private val ColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = TealDark,
    secondary = Color(0xFF4F6F69),
    secondaryContainer = Color(0xFFD2E8E4),
    onSecondaryContainer = Color(0xFF0B1F1C),
    background = Surface,
    surface = Color.White,
    onBackground = Color(0xFF17201E),
    onSurface = Color(0xFF17201E),
    surfaceVariant = Color(0xFFDCE5E3),
    onSurfaceVariant = Color(0xFF3F4947),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F6F4),
    surfaceContainer = Color(0xFFECF2F0),
    surfaceContainerHigh = Color(0xFFE4ECEA),
    surfaceContainerHighest = Color(0xFFDDE7E5),
    outline = Color(0xFF6F7977),
    outlineVariant = Color(0xFFBFC9C6),
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun GaransiKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        content = content
    )
}
