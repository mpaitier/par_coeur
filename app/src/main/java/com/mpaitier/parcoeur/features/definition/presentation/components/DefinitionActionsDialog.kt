package com.mpaitier.parcoeur.features.definition.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.exerciseActionRes
import com.mpaitier.parcoeur.features.learning.presentation.components.levelLabel

// Asked when a definition is tapped: read it, or play the exercise of the next level
// ("S'entraîner" once it is learned)
@Composable
fun DefinitionActionsDialog(
    definition: Definition,
    onShowDefinition: () -> Unit,
    onExercise: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = definition.term) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LevelTimeline(level = definition.level)
                Text(text = levelLabel(definition.level), style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onExercise) {
                Text(text = stringResource(exerciseActionRes(definition.level)))
            }
        },
        dismissButton = {
            TextButton(onClick = onShowDefinition) {
                Text(text = stringResource(R.string.definition_show))
            }
        }
    )
}
