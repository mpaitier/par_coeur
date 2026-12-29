package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.RoundStep

private val BAR_HEIGHT = 18.dp
private val PIECE_HEIGHT = 8.dp
private val CURRENT_HEIGHT = 14.dp

// The piece of the card on screen is at least this wide, to be found in a long round
private val CURRENT_MIN_WIDTH = 6.dp
private val CURRENT_BORDER = 2.dp

// Gap between two pieces, at most this share of the room of a card: a long round keeps its colors
private val MAX_GAP = 3.dp
private const val GAP_SHARE = 0.2f

// Share of the color of the last result on a card still to do, the rest is the background
private const val PREVIOUS_SHARE = 0.4f

// The round at a glance: one piece per card, which takes the color of its
// result. A card still to do has the color of its last result, lighter. The card
// on screen, at index current, has a taller piece with a border.
@Composable
fun RoundProgressBar(steps: List<RoundStep>, current: Int, modifier: Modifier = Modifier) {
    val done = steps.count { it.isDone }
    val description = stringResource(R.string.flashcard_training_progress, done, steps.size)
    val emptyColor = MaterialTheme.colorScheme.outlineVariant
    val borderColor = MaterialTheme.colorScheme.onSurface
    val surface = MaterialTheme.colorScheme.surface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = done.toFloat(),
                    range = 0f..steps.size.coerceAtLeast(1).toFloat()
                )
            }
    ) {
        if (steps.isEmpty() || size.width < CURRENT_MIN_WIDTH.toPx()) return@Canvas
        val room = size.width / steps.size
        val gap = minOf(MAX_GAP.toPx(), room * GAP_SHARE)

        fun drawPiece(index: Int, width: Float, height: Float, bordered: Boolean) {
            val middle = room * (index + 0.5f)
            // Within the bar, even at its ends
            val left = (middle - width / 2).coerceIn(0f, size.width - width)
            val topLeft = Offset(left, (size.height - height) / 2)
            val pieceSize = Size(width, height)
            val corner = CornerRadius(minOf(width, height) / 2)
            val step = steps[index]
            val color = step.result?.let { resultColor(it) }
                ?: step.previous?.let { lerp(surface, resultColor(it), PREVIOUS_SHARE) }
                ?: emptyColor
            drawRoundRect(color = color, topLeft = topLeft, size = pieceSize, cornerRadius = corner)
            if (bordered) {
                drawRoundRect(
                    color = borderColor,
                    topLeft = topLeft,
                    size = pieceSize,
                    cornerRadius = corner,
                    style = Stroke(width = CURRENT_BORDER.toPx())
                )
            }
        }

        steps.indices.filter { it != current }.forEach { index ->
            drawPiece(index = index, width = room - gap, height = PIECE_HEIGHT.toPx(), bordered = false)
        }
        // Last, over its neighbors when it is wider than its room
        if (current in steps.indices) {
            val width = maxOf(room - gap, CURRENT_MIN_WIDTH.toPx())
            drawPiece(index = current, width = width, height = CURRENT_HEIGHT.toPx(), bordered = true)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoundProgressBarPreview() {
    ParCoeurTheme {
        RoundProgressBar(
            steps = listOf(
                RoundStep(result = FlashcardResult.WRONG),
                RoundStep(result = FlashcardResult.ALMOST),
                RoundStep(result = FlashcardResult.RIGHT),
                RoundStep(previous = FlashcardResult.WRONG),
                RoundStep()
            ),
            current = 3
        )
    }
}
