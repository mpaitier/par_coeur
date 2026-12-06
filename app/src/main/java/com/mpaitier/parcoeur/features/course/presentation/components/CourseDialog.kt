package com.mpaitier.parcoeur.features.course.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.ColorPickerDialog
import com.mpaitier.parcoeur.shared.components.ColorSwatch

// Creates or edits a course: its name, its color and whether its chapters are numbered
@Composable
fun CourseDialog(
    title: String,
    confirmLabel: String,
    initialColor: Int,
    recentColors: List<Int>,
    onConfirm: (name: String, color: Int, numberedChapters: Boolean) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    initialNumberedChapters: Boolean = false
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var color by rememberSaveable { mutableIntStateOf(initialColor) }
    var numberedChapters by rememberSaveable { mutableStateOf(initialNumberedChapters) }
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.course_name_label)) },
                    singleLine = true
                )
                OutlinedButton(onClick = { showColorPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    ColorSwatch(color = color, size = 20.dp)
                    Text(text = stringResource(R.string.course_color_label), modifier = Modifier.padding(start = 8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = stringResource(R.string.course_numbered_chapters), modifier = Modifier.weight(1f))
                    Switch(checked = numberedChapters, onCheckedChange = { numberedChapters = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim(), color, numberedChapters) }, enabled = name.isNotBlank()) {
                Text(text = confirmLabel)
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
            initialColor = color,
            recentColors = recentColors,
            onConfirm = {
                color = it
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
}
