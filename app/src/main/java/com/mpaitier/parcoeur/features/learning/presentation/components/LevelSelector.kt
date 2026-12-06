package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// One chip per level. The row scrolls on narrow screens.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelector(selected: LearningLevel, onSelect: (LearningLevel) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LearningLevel.entries.forEach { level ->
            FilterChip(
                selected = level == selected,
                onClick = { onSelect(level) },
                label = { Text(text = levelLabel(level)) }
            )
        }
    }
}
