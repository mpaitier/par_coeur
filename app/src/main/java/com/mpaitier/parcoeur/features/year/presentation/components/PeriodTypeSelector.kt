package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType

private val TrackWidth = 64.dp
private val TrackHeight = 32.dp
private val ThumbSize = 24.dp
private val ThumbMargin = 4.dp

// Semesters or trimesters: two choices of equal weight, not an on/off switch.
// The chosen word is large, bold and colored; the triangle in the middle sits
// on its side and points towards it. A tap on a word or on the triangle switches.
@Composable
fun PeriodTypeSelector(type: PeriodType, onChange: (PeriodType) -> Unit, modifier: Modifier = Modifier) {
    val trimesters = type == PeriodType.TRIMESTER
    val other = if (trimesters) PeriodType.SEMESTER else PeriodType.TRIMESTER

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChoiceLabel(
            text = stringResource(R.string.year_semesters),
            chosen = !trimesters,
            onClick = { onChange(PeriodType.SEMESTER) }
        )
        TriangleToggle(pointsRight = trimesters, onClick = { onChange(other) })
        ChoiceLabel(
            text = stringResource(R.string.year_trimesters),
            chosen = trimesters,
            onClick = { onChange(PeriodType.TRIMESTER) }
        )
    }
}

@Composable
private fun ChoiceLabel(text: String, chosen: Boolean, onClick: () -> Unit) {
    val color by animateColorAsState(
        targetValue = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "choice-color"
    )
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .semantics { selected = chosen }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        style = if (chosen) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
        color = color
    )
}

// A track of the same color in both states, with a triangle that slides to
// one end and points outwards, towards the chosen word
@Composable
private fun TriangleToggle(pointsRight: Boolean, onClick: () -> Unit) {
    val offset by animateDpAsState(
        targetValue = if (pointsRight) TrackWidth - ThumbSize - ThumbMargin else ThumbMargin,
        label = "triangle-offset"
    )
    val triangleColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(width = TrackWidth, height = TrackHeight)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(
            modifier = Modifier
                // Lambda overload: the animation moves the triangle without recomposing
                .offset { IntOffset(offset.roundToPx(), 0) }
                .size(ThumbSize)
                // Drawn pointing right, mirrored to point left
                .graphicsLayer { scaleX = if (pointsRight) 1f else -1f }
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.2f, size.height * 0.15f)
                lineTo(size.width * 0.9f, size.height * 0.5f)
                lineTo(size.width * 0.2f, size.height * 0.85f)
                close()
            }
            drawPath(path = path, color = triangleColor)
        }
    }
}
