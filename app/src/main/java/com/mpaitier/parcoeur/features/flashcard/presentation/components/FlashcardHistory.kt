package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult

// The last results of a flashcard on an arrow, the most recent on the right,
// next to the head. Each review pushes the older ones to the left. Missing
// results (fewer than four reviews) are small dots.
@Composable
fun FlashcardHistory(results: List<FlashcardResult>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.outline
    val emptyColor = MaterialTheme.colorScheme.onSurface
    val slots = List(Flashcard.HISTORY_SIZE - results.size.coerceAtMost(Flashcard.HISTORY_SIZE)) { null } +
        results.takeLast(Flashcard.HISTORY_SIZE)
    val labels = results.map { resultLabel(it) }
    val description = if (labels.isEmpty()) {
        stringResource(R.string.flashcard_never_reviewed)
    } else {
        stringResource(R.string.flashcard_history, labels.joinToString())
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
            .semantics { contentDescription = description }
    ) {
        val radius = 8.dp.toPx()
        val emptyRadius = 3.dp.toPx()
        val lineWidth = 2.dp.toPx()
        val head = 6.dp.toPx()
        val headRoom = 16.dp.toPx()
        val y = center.y
        val tip = size.width - lineWidth
        val step = (size.width - 2 * radius - headRoom) / (Flashcard.HISTORY_SIZE - 1)

        drawLine(lineColor, Offset(radius, y), Offset(tip, y), strokeWidth = lineWidth)
        drawLine(lineColor, Offset(tip - head, y - head), Offset(tip, y), lineWidth, cap = StrokeCap.Round)
        drawLine(lineColor, Offset(tip - head, y + head), Offset(tip, y), lineWidth, cap = StrokeCap.Round)
        slots.forEachIndexed { index, result ->
            val point = Offset(radius + index * step, y)
            if (result == null) {
                drawCircle(color = emptyColor, radius = emptyRadius, center = point)
            } else {
                drawResultMark(result = result, center = point, radius = radius)
            }
        }
    }
}
