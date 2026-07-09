package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeonDarkColorScheme =
  darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color.Black,
    primaryContainer = NeonSurface,
    onPrimaryContainer = NeonCyan,
    secondary = NeonPurple,
    onSecondary = Color.White,
    secondaryContainer = NeonSurfaceLight,
    onSecondaryContainer = NeonPurpleDeep,
    tertiary = NeonCyan,
    background = NeonBackground,
    onBackground = NeonTextPrimary,
    surface = NeonSurface,
    onSurface = NeonTextPrimary,
    surfaceVariant = NeonSurfaceLight,
    onSurfaceVariant = NeonTextSecondary,
    outline = NeonSurfaceLight,
    outlineVariant = NeonSurfaceLight
  )

@Composable
fun MyApplicationTheme(
  // Ignoramos el tema del sistema, forzamos Neon Dark
  content: @Composable () -> Unit,
) {
  MaterialTheme(
      colorScheme = NeonDarkColorScheme, 
      typography = Typography, 
      content = content
  )
}
