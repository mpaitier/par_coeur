package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.core.theme.LevelColors
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// One point per level, linked by a line. Passed levels are filled with the color of the
// progress (red, orange, yellow, green). A level passed with few blanks only shows as a ring.
@Composable
fun LevelTimeline(level: LearningLevel, modifier: Modifier = Modifier) {
    val inactiveColor = MaterialTheme.colorScheme.outlineVariant
    val completed = level.completedLevels
    val doneColor = LevelColors.getOrNull(completed - 1) ?: inactiveColor
    val halfwayColor = LevelColors.getOrNull(completed) ?: inactiveColor
    val description = levelLabel(level)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
            .semantics { contentDescription = description }
    ) {
        val radius = 6.dp.toPx()
        val lineWidth = 3.dp.toPx()
        val step = (size.width - 2 * radius) / (LearningLevel.LEVEL_COUNT - 1)
        val points = (0 until LearningLevel.LEVEL_COUNT).map { Offset(x = radius + it * step, y = center.y) }

        // A segment is colored once the point at its end is reached
        points.zipWithNext().forEachIndexed { index, (start, end) ->
            val color = if (index + 1 < completed) doneColor else inactiveColor
            drawLine(color = color, start = start, end = end, strokeWidth = lineWidth)
        }
        points.forEachIndexed { index, point ->
            when {
                index < completed -> drawCircle(color = doneColor, radius = radius, center = point)

                index == completed && level.isHalfway -> {
                    drawCircle(color = inactiveColor, radius = radius, center = point)
                    drawCircle(
                        color = halfwayColor,
                        radius = radius - lineWidth / 2,
                        center = point,
                        style = Stroke(width = lineWidth)
                    )
                }

                else -> drawCircle(color = inactiveColor, radius = radius, center = point)
            }
        }
    }
}
