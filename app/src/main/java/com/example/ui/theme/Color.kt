package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush

// Neon Dark Palette (Based on provided image)
val NeonBackground = Color(0xFF1A183E)
val NeonSurface = Color(0xFF231E51) // slightly lighter for cards
val NeonSurfaceLight = Color(0xFF332975) // for borders or hovered items
val NeonCyan = Color(0xFF00E5FF)
val NeonPurple = Color(0xFF9D4EDD)
val NeonPurpleDeep = Color(0xFF6A00F4)
val NeonTextPrimary = Color(0xFFFFFFFF)
val NeonTextSecondary = Color(0xFF9EA3B8)

// App Global Background Gradients (if needed, but user requested solid #1A183E)
// We'll keep the brush definitions for compatibility with existing code
val GlobalGradientDark = Brush.linearGradient(
    colors = listOf(
        NeonBackground,
        NeonBackground
    )
)
val GlobalGradientLight = GlobalGradientDark // Forcing dark mode

// Modern UI - Glassmorphism & Gradients
val GlassSurfaceDark = NeonSurface
val GlassBorderDark = NeonSurfaceLight
val GlassSurfaceLight = GlassSurfaceDark
val GlassBorderLight = GlassBorderDark

// Colorful progress indicator gradient
val ProgressGradient = Brush.sweepGradient(
    colors = listOf(
        NeonCyan,
        NeonPurple,
        NeonPurpleDeep,
        NeonCyan
    )
)
