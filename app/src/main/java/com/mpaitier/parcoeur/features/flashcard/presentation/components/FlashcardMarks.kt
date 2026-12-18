package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.LevelColors
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult

// Blue of a right answer found with the hint
private val HintColor = Color(0xFF2196F3)

// Fixed colors, like the learning levels, so a result reads the same in light and dark mode
fun resultColor(result: FlashcardResult): Color = when (result) {
    FlashcardResult.WRONG -> LevelColors[0]
    FlashcardResult.ALMOST -> LevelColors[1]
    FlashcardResult.HINT -> HintColor
    FlashcardResult.RIGHT -> LevelColors[3]
}

@Composable
fun resultLabel(result: FlashcardResult): String = stringResource(
    when (result) {
        FlashcardResult.WRONG -> R.string.flashcard_result_wrong
        FlashcardResult.ALMOST -> R.string.flashcard_result_almost
        FlashcardResult.HINT -> R.string.flashcard_result_hint
        FlashcardResult.RIGHT -> R.string.flashcard_result_right
    }
)

// Proportions of the symbol, compared to the radius of its circle
private const val SYMBOL_SCALE = 0.45f
private const val SYMBOL_STROKE = 0.28f

// A circle of the color of the result with its symbol in white: a cross for
// wrong, a wave for almost, a check for right, with the hint or not
fun DrawScope.drawResultMark(result: FlashcardResult, center: Offset, radius: Float) {
    drawCircle(color = resultColor(result), radius = radius, center = center)
    val r = radius * SYMBOL_SCALE
    val x = center.x
    val y = center.y
    val path = Path()
    when (result) {
        FlashcardResult.WRONG -> {
            path.moveTo(x - r, y - r)
            path.lineTo(x + r, y + r)
            path.moveTo(x + r, y - r)
            path.lineTo(x - r, y + r)
        }

        FlashcardResult.ALMOST -> {
            path.moveTo(x - r * 1.1f, y + r * 0.1f)
            path.cubicTo(x - r * 0.75f, y - r * 0.7f, x - r * 0.35f, y - r * 0.7f, x, y)
            path.cubicTo(x + r * 0.35f, y + r * 0.7f, x + r * 0.75f, y + r * 0.7f, x + r * 1.1f, y - r * 0.1f)
        }

        FlashcardResult.HINT, FlashcardResult.RIGHT -> {
            path.moveTo(x - r * 0.95f, y + r * 0.05f)
            path.lineTo(x - r * 0.3f, y + r * 0.7f)
            path.lineTo(x + r, y - r * 0.6f)
        }
    }
    drawPath(
        path = path,
        color = Color.White,
        style = Stroke(width = radius * SYMBOL_STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

// One result on its own, as on the corner of a flashcard during the training
@Composable
fun ResultBadge(result: FlashcardResult, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    val description = resultLabel(result)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        drawResultMark(result = result, center = center, radius = this.size.minDimension / 2)
    }
}
