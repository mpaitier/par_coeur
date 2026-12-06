package com.mpaitier.parcoeur.shared.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

// The 12 colors offered everywhere a color is chosen (ARGB)
val presetColors: List<Int> = listOf(
    0xFFF44336,
    0xFFE91E63,
    0xFF9C27B0,
    0xFF673AB7,
    0xFF3F51B5,
    0xFF2196F3,
    0xFF00BCD4,
    0xFF009688,
    0xFF4CAF50,
    0xFFCDDC39,
    0xFFFFC107,
    0xFFFF9800
).map { it.toInt() }

private const val SWATCHES_PER_ROW = 6
private const val MAX_HUE = 360f
private const val HUE_STOPS = 12
private const val RGB_MASK = 0xFFFFFF
private const val OPAQUE = 0xFF000000.toInt()
private val hexColorRegex = Regex("^#?[0-9A-Fa-f]{6}$")

// "#RRGGBB" for an ARGB color
fun Int.toHexColor(): String = "#" + (this and RGB_MASK).toString(16).padStart(6, '0').uppercase()

// ARGB color for "#RRGGBB" or "RRGGBB", null when the text is not a valid code
fun String.parseHexColor(): Int? = trim()
    .takeIf { hexColorRegex.matches(it) }
    ?.removePrefix("#")
    ?.toInt(16)
    ?.let { OPAQUE or it }

private fun hsvColor(hue: Float, saturation: Float, brightness: Float): Color =
    Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)))

private fun Int.toHsv(): FloatArray = FloatArray(3).also { AndroidColor.colorToHSV(this, it) }

@Composable
fun ColorSwatch(
    color: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    size: Dp = 36.dp,
    onClick: (() -> Unit)? = null
) {
    val selectionBorder = if (selected) {
        Modifier.border(width = 3.dp, color = MaterialTheme.colorScheme.onSurface, shape = CircleShape)
    } else {
        Modifier
    }
    val click = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(color))
            .then(selectionBorder)
            .then(click)
    )
}

// 12 preset colors, the recent colors, and a custom color set with sliders or a hex code
@Composable
fun ColorPickerDialog(initialColor: Int, recentColors: List<Int>, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    val initialHsv = initialColor.toHsv()
    var selectedColor by rememberSaveable { mutableIntStateOf(initialColor) }
    var hue by rememberSaveable { mutableFloatStateOf(initialHsv[0]) }
    var saturation by rememberSaveable { mutableFloatStateOf(initialHsv[1]) }
    var brightness by rememberSaveable { mutableFloatStateOf(initialHsv[2]) }
    var hexText by rememberSaveable { mutableStateOf(initialColor.toHexColor()) }

    // A swatch or a hex code: the exact color is kept, sliders follow
    fun selectColor(color: Int, updateHex: Boolean = true) {
        selectedColor = color
        val hsv = color.toHsv()
        hue = hsv[0]
        saturation = hsv[1]
        brightness = hsv[2]
        if (updateHex) hexText = color.toHexColor()
    }

    // A slider moved: the color is computed from the three values
    fun updateFromSliders() {
        selectedColor = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
        hexText = selectedColor.toHexColor()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.color_picker_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionLabel(text = stringResource(R.string.color_presets))
                SwatchGrid(colors = presetColors, selectedColor = selectedColor, onSelect = { selectColor(it) })

                if (recentColors.isNotEmpty()) {
                    SectionLabel(text = stringResource(R.string.color_recent))
                    SwatchGrid(colors = recentColors, selectedColor = selectedColor, onSelect = { selectColor(it) })
                }

                SectionLabel(text = stringResource(R.string.color_custom))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ColorSwatch(color = selectedColor, size = 48.dp)
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { text ->
                            hexText = text
                            text.parseHexColor()?.let { selectColor(it, updateHex = false) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.color_hex_label)) },
                        singleLine = true,
                        isError = hexText.parseHexColor() == null
                    )
                }
                // Each bar shows the colors it can give, the two other values staying as they are
                GradientSlider(
                    label = stringResource(R.string.color_hue),
                    value = hue,
                    valueRange = 0f..MAX_HUE,
                    gradient = (0..HUE_STOPS).map { hsvColor(MAX_HUE * it / HUE_STOPS, saturation, brightness) },
                    thumbColor = selectedColor,
                    onValueChange = {
                        hue = it
                        updateFromSliders()
                    }
                )
                GradientSlider(
                    label = stringResource(R.string.color_saturation),
                    value = saturation,
                    valueRange = 0f..1f,
                    gradient = listOf(hsvColor(hue, 0f, brightness), hsvColor(hue, 1f, brightness)),
                    thumbColor = selectedColor,
                    onValueChange = {
                        saturation = it
                        updateFromSliders()
                    }
                )
                GradientSlider(
                    label = stringResource(R.string.color_brightness),
                    value = brightness,
                    valueRange = 0f..1f,
                    gradient = listOf(hsvColor(hue, saturation, 0f), hsvColor(hue, saturation, 1f)),
                    thumbColor = selectedColor,
                    onValueChange = {
                        brightness = it
                        updateFromSliders()
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedColor) }) {
                Text(text = stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SwatchGrid(colors: List<Int>, selectedColor: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.chunked(SWATCHES_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { color ->
                    ColorSwatch(color = color, selected = color == selectedColor, onClick = { onSelect(color) })
                }
            }
        }
    }
}

// Horizontal bar filled with a gradient, with a round thumb placed at the current value.
// Tap or drag anywhere on the bar to change the value.
@Composable
private fun GradientSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    gradient: List<Color>,
    thumbColor: Int,
    onValueChange: (Float) -> Unit
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val span = valueRange.endInclusive - valueRange.start
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val thumbRadius = 11.dp
    val trackHeight = 12.dp

    // Value under the finger; the thumb stays fully visible at both ends
    fun PointerInputScope.valueAt(x: Float): Float {
        val radius = thumbRadius.toPx()
        val usableWidth = (size.width - 2 * radius).coerceAtLeast(1f)
        return valueRange.start + ((x - radius) / usableWidth).coerceIn(0f, 1f) * span
    }

    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(thumbRadius * 2 + 8.dp)
                .pointerInput(valueRange) {
                    detectTapGestures { offset -> currentOnValueChange(valueAt(offset.x)) }
                }
                .pointerInput(valueRange) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> currentOnValueChange(valueAt(offset.x)) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            currentOnValueChange(valueAt(change.position.x))
                        }
                    )
                }
        ) {
            val radius = thumbRadius.toPx()
            val track = trackHeight.toPx()
            val usableWidth = size.width - 2 * radius
            drawRoundRect(
                brush = Brush.horizontalGradient(colors = gradient, startX = radius, endX = size.width - radius),
                topLeft = Offset(x = radius, y = center.y - track / 2),
                size = Size(width = usableWidth, height = track),
                cornerRadius = CornerRadius(track / 2)
            )
            val thumbCenter = Offset(x = radius + fraction * usableWidth, y = center.y)
            drawCircle(color = Color.White, radius = radius, center = thumbCenter)
            drawCircle(color = Color(thumbColor), radius = radius - 3.dp.toPx(), center = thumbCenter)
        }
    }
}
