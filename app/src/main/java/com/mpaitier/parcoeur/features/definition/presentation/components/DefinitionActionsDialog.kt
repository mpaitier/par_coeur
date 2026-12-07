package com.mpaitier.parcoeur.features.definition.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.levelLabel

// Asked when a definition is tapped: next level (or training once learned),
// read the definition, or edit it
@Composable
fun DefinitionActionsDialog(
    definition: Definition,
    onExercise: () -> Unit,
    onShowDefinition: () -> Unit,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = definition.term) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LevelTimeline(level = definition.level)
                Text(text = levelLabel(definition.level), style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ActionRow(
                    iconRes = R.drawable.ic_arrow_upward,
                    label = stringResource(
                        if (definition.level.isLearned) {
                            R.string.exercise_action_train
                        } else {
                            R.string.definition_action_next
                        }
                    ),
                    onClick = onExercise
                )
                ActionRow(
                    iconRes = R.drawable.ic_visibility,
                    label = stringResource(R.string.definition_show),
                    onClick = onShowDefinition
                )
                ActionRow(iconRes = R.drawable.ic_edit, label = stringResource(R.string.action_edit), onClick = onEdit)
                ActionRow(
                    iconRes = if (definition.isPublic) R.drawable.ic_lock else R.drawable.ic_public,
                    label = stringResource(
                        if (definition.isPublic) R.string.visibility_make_private else R.string.visibility_make_public
                    ),
                    onClick = onToggleVisibility
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun ActionRow(@DrawableRes iconRes: Int, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(text = label, modifier = Modifier.padding(start = 16.dp), style = MaterialTheme.typography.bodyLarge)
    }
}
