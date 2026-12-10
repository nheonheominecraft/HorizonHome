package dev.horizonhome.ui.theme

import androidx.compose.ui.graphics.Color

/** Switchable palettes (customizable themes, per plan section 8). */
data class HomePalette(
    val name: String,
    val background: Color,
    val surface: Color,
    val accent: Color,
    val onBackground: Color,
)

val DarkPalette = HomePalette(
    name = "Dark",
    background = Color(0xFF2D2D2D),
    surface = Color(0xFF3C3C3C),
    accent = Color(0xFF00C3E3),
    onBackground = Color(0xFFEDEDED),
)

val LightPalette = HomePalette(
    name = "Light",
    background = Color(0xFFEBEBEB),
    surface = Color(0xFFFFFFFF),
    accent = Color(0xFFE60012),
    onBackground = Color(0xFF2D2D2D),
)

val Palettes = listOf(DarkPalette, LightPalette)
