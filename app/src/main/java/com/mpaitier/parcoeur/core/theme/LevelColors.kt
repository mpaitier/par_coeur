package com.mpaitier.parcoeur.core.theme

import androidx.compose.ui.graphics.Color

// Color of the learning timeline once 1, 2, 3 or 4 levels are passed.
// Fixed colors (not from the theme) so that progress reads the same in light and dark mode.
val LevelColors: List<Color> = listOf(
    Color(0xFFF44336),
    Color(0xFFFF9800),
    Color(0xFFFFC107),
    Color(0xFF4CAF50)
)
