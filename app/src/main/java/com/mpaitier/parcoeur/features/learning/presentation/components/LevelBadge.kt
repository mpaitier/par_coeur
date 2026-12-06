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
        LearningLevel.NOT_STARTED -> R.string.level_not_started
        LearningLevel.LEVEL_1_FEW_BLANKS -> R.string.level_1_few_blanks
        LearningLevel.LEVEL_1_MANY_BLANKS -> R.string.level_1_many_blanks
        LearningLevel.LEVEL_2_FEW_BLANKS -> R.string.level_2_few_blanks
        LearningLevel.LEVEL_2_MANY_BLANKS -> R.string.level_2_many_blanks
        LearningLevel.LEVEL_3_FEW_BLANKS -> R.string.level_3_few_blanks
        LearningLevel.LEVEL_3_MANY_BLANKS -> R.string.level_3_many_blanks
        LearningLevel.LEVEL_4 -> R.string.level_4
    }
)

// Small colored label showing the level of a definition
@Composable
fun LevelBadge(level: LearningLevel, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (level.completedLevels) {
        0 -> colors.surfaceVariant to colors.onSurfaceVariant
        LearningLevel.LEVEL_COUNT -> colors.primaryContainer to colors.onPrimaryContainer
        else -> colors.tertiaryContainer to colors.onTertiaryContainer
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
