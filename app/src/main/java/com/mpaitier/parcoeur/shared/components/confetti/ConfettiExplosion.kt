package com.mpaitier.parcoeur.shared.components.confetti

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.mpaitier.parcoeur.core.theme.LevelColors
import kotlinx.coroutines.currentCoroutineContext

private const val PIECE_COUNT = 160
private const val DURATION_SECONDS = 4f
private const val FADE_SECONDS = 0.8f
private const val NANOS_PER_SECOND = 1_000_000_000f

// Height of the explosion, as a share of the screen
private const val CENTER_Y = 0.35f

// A piece is a rectangle, less high than wide
private const val HEIGHT_RATIO = 0.6f

private val ConfettiColors = LevelColors + listOf(Color(0xFF2196F3), Color(0xFF9C27B0), Color(0xFFE91E63))

// One explosion of confetti drawn over the screen, which can still be used under
// it. onEnd is called once the pieces are gone, to remove it. Skipped when the
// animations are turned off on the phone.
@Composable
fun ConfettiExplosion(onEnd: () -> Unit, modifier: Modifier = Modifier) {
    val currentOnEnd by rememberUpdatedState(onEnd)
    val pieces = remember { confettiPieces(count = PIECE_COUNT, colorCount = ConfettiColors.size) }
    var seconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        if (currentCoroutineContext()[MotionDurationScale]?.scaleFactor != 0f) {
            val start = withFrameNanos { it }
            while (seconds < DURATION_SECONDS) {
                seconds = withFrameNanos { it - start } / NANOS_PER_SECOND
            }
        }
        currentOnEnd()
    }

    // The time is only read while drawing: a frame draws again, without recomposing
    Canvas(modifier = modifier.fillMaxSize()) {
        // Nothing before the first frame, so that nothing flashes when it is skipped
        if (seconds == 0f) return@Canvas
        val alpha = ((DURATION_SECONDS - seconds) / FADE_SECONDS).coerceIn(0f, 1f)
        val center = Offset(x = size.width / 2f, y = size.height * CENTER_Y)
        pieces.forEach { piece ->
            val place = center + Offset(x = piece.x(seconds), y = piece.y(seconds)) * density
            val width = piece.size * density * piece.widthShare(seconds)
            val height = piece.size * density * HEIGHT_RATIO
            rotate(degrees = piece.angle(seconds), pivot = place) {
                drawRect(
                    color = ConfettiColors[piece.colorIndex],
                    topLeft = place - Offset(x = width / 2f, y = height / 2f),
                    size = Size(width = width, height = height),
                    alpha = alpha
                )
            }
        }
    }
}
