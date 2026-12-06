package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

@Composable
fun levelLabel(level: LearningLevel): String = stringResource(
    when (level) {
        LearningLevel.NEW -> R.string.level_new
        LearningLevel.LEARNING -> R.string.level_learning
        LearningLevel.FAMILIAR -> R.string.level_familiar
        LearningLevel.LEARNED -> R.string.level_learned
    }
)

// Small colored label showing the level of a definition
@Composable
fun LevelBadge(level: LearningLevel, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (level) {
        LearningLevel.NEW -> colors.surfaceVariant to colors.onSurfaceVariant
        LearningLevel.LEARNING -> colors.errorContainer to colors.onErrorContainer
        LearningLevel.FAMILIAR -> colors.tertiaryContainer to colors.onTertiaryContainer
        LearningLevel.LEARNED -> colors.primaryContainer to colors.onPrimaryContainer
    }

    LevelBadgeSurface(label = levelLabel(level), container = container, content = content, modifier = modifier)
}

@Composable
private fun LevelBadgeSurface(label: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.small, color = container, contentColor = content) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
