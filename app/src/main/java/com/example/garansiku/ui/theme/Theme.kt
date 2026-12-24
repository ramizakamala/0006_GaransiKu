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
