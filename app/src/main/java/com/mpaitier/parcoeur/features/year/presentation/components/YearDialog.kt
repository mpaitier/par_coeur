package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.shared.components.ColorPickerDialog
import com.mpaitier.parcoeur.shared.components.ColorSwatch

// What the year dialog edits
data class YearDraft(
    val level: StudyLevel = StudyLevel.FIRST,
    val naming: LevelNaming = LevelNaming.DEGREE,
    val color: Int = StudyYear.DEFAULT_COLOR,
    val periodType: PeriodType = PeriodType.SEMESTER
) {
    companion object {
        fun of(year: StudyYear) = YearDraft(year.level, year.naming, year.color, year.periodType)
    }
}

// Level, color and split of a year. The switch is off for semesters, on for trimesters.
// editing changes the title and the confirm button.
@Composable
fun YearDialog(
    initial: YearDraft,
    recentColors: List<Int>,
    editing: Boolean,
    onConfirm: (YearDraft) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf(initial) }
    var showColorPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(if (editing) R.string.year_edit_title else R.string.year_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LevelPicker(
                    level = draft.level,
                    naming = draft.naming,
                    onPick = { level, naming -> draft = draft.copy(level = level, naming = naming) }
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.year_color_label),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    ColorSwatch(color = draft.color, onClick = { showColorPicker = true })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val trimesters = draft.periodType == PeriodType.TRIMESTER
                    SplitLabel(text = stringResource(R.string.year_semesters), active = !trimesters)
                    Switch(
                        checked = trimesters,
                        onCheckedChange = { checked ->
                            draft = draft.copy(periodType = if (checked) PeriodType.TRIMESTER else PeriodType.SEMESTER)
                        }
                    )
                    SplitLabel(text = stringResource(R.string.year_trimesters), active = trimesters)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(draft) }) {
                Text(text = stringResource(if (editing) R.string.action_save else R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = draft.color,
            recentColors = recentColors,
            onConfirm = { color ->
                draft = draft.copy(color = color)
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
}

@Composable
private fun SplitLabel(text: String, active: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    )
}
