package com.mpaitier.parcoeur.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils

// Color scheme built from the hue of a course only: the saturation and the
// lightness are the same for every course, so #9C27B0 and #DA00FF give the
// same theme even if their cards look different. Each Material 3 role gets
// the lightness it expects. The error and tertiary colors of the app are kept.
fun courseColorScheme(seed: Int, darkTheme: Boolean, base: ColorScheme): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed, hsl)
    val hue = hsl[0]
    // A grey course has no real hue: its theme stays grey
    val accent = if (hsl[1] < GREY_SATURATION) 0f else ACCENT_SATURATION
    val neutral = if (hsl[1] < GREY_SATURATION) 0f else NEUTRAL_SATURATION

    fun tone(lightness: Float, sat: Float = accent) = Color(ColorUtils.HSLToColor(floatArrayOf(hue, sat, lightness)))

    return if (darkTheme) {
        base.copy(
            primary = tone(0.75f),
            onPrimary = tone(0.18f),
            primaryContainer = tone(0.30f),
            onPrimaryContainer = tone(0.90f),
            inversePrimary = tone(0.40f),
            secondary = tone(0.75f, accent * SECONDARY_RATIO),
            onSecondary = tone(0.18f, accent * SECONDARY_RATIO),
            secondaryContainer = tone(0.28f, accent * SECONDARY_RATIO),
            onSecondaryContainer = tone(0.90f, accent * SECONDARY_RATIO),
            background = tone(0.07f, neutral),
            onBackground = tone(0.90f, neutral),
            surface = tone(0.07f, neutral),
            onSurface = tone(0.90f, neutral),
            surfaceVariant = tone(0.25f, neutral),
            onSurfaceVariant = tone(0.80f, neutral),
            surfaceTint = tone(0.75f),
            surfaceContainerLowest = tone(0.04f, neutral),
            surfaceContainerLow = tone(0.09f, neutral),
            surfaceContainer = tone(0.11f, neutral),
            surfaceContainerHigh = tone(0.14f, neutral),
            surfaceContainerHighest = tone(0.18f, neutral),
            outline = tone(0.60f, neutral),
            outlineVariant = tone(0.30f, neutral)
        )
    } else {
        base.copy(
            primary = tone(0.40f),
            onPrimary = Color.White,
            primaryContainer = tone(0.88f),
            onPrimaryContainer = tone(0.15f),
            inversePrimary = tone(0.80f),
            secondary = tone(0.40f, accent * SECONDARY_RATIO),
            onSecondary = Color.White,
            secondaryContainer = tone(0.89f, accent * SECONDARY_RATIO),
            onSecondaryContainer = tone(0.15f, accent * SECONDARY_RATIO),
            background = tone(0.98f, neutral),
            onBackground = tone(0.11f, neutral),
            surface = tone(0.98f, neutral),
            onSurface = tone(0.11f, neutral),
            surfaceVariant = tone(0.90f, neutral),
            onSurfaceVariant = tone(0.30f, neutral),
            surfaceTint = tone(0.40f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = tone(0.96f, neutral),
            surfaceContainer = tone(0.94f, neutral),
            surfaceContainerHigh = tone(0.92f, neutral),
            surfaceContainerHighest = tone(0.90f, neutral),
            outline = tone(0.50f, neutral),
            outlineVariant = tone(0.80f, neutral)
        )
    }
}

private const val GREY_SATURATION = 0.08f
private const val ACCENT_SATURATION = 0.55f
private const val SECONDARY_RATIO = 0.4f
private const val NEUTRAL_SATURATION = 0.16f
