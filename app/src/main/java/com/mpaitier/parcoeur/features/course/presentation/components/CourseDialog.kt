package com.mpaitier.parcoeur.features.course.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.ColorPickerDialog
import com.mpaitier.parcoeur.shared.components.ColorSwatch

// Creates or edits a course: its name and its color
@Composable
fun CourseDialog(
    title: String,
    confirmLabel: String,
    initialColor: Int,
    recentColors: List<Int>,
    onConfirm: (name: String, color: Int) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = ""
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var color by rememberSaveable { mutableIntStateOf(initialColor) }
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
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim(), color) }, enabled = name.isNotBlank()) {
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
