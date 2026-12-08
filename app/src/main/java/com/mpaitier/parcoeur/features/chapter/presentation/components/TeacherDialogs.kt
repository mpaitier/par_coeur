package com.mpaitier.parcoeur.features.chapter.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.shared.components.TextInputDialog

// Teachers of the course: add one with the field at the bottom, tap a name to rename it.
// info is shown above the list, e.g. right after the course is created.
@Composable
fun ManageTeachersDialog(
    teachers: List<Teacher>,
    onAdd: (name: String) -> Unit,
    onRename: (id: String, name: String) -> Unit,
    onRemove: (id: String) -> Unit,
    onDismiss: () -> Unit,
    info: String? = null
) {
    var newName by rememberSaveable { mutableStateOf("") }
    var renamingId by rememberSaveable { mutableStateOf<String?>(null) }
    val add = {
        if (newName.isNotBlank()) {
            onAdd(newName)
            newName = ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.teachers_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                info?.let {
                    Text(
                        text = it,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (teachers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.teachers_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                teachers.forEach { teacher ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = teacher.name,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { renamingId = teacher.id }
                                .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        IconButton(onClick = { onRemove(teacher.id) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.teachers_remove, teacher.name)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(text = stringResource(R.string.teachers_name)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { add() })
                    )
                    IconButton(onClick = add, enabled = newName.isNotBlank()) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(R.string.teachers_add)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_ok))
            }
        }
    )

    teachers.firstOrNull { it.id == renamingId }?.let { teacher ->
        TextInputDialog(
            title = stringResource(R.string.teachers_rename),
            label = stringResource(R.string.teachers_name),
            confirmLabel = stringResource(R.string.action_rename),
            initialValue = teacher.name,
            onConfirm = { name ->
                renamingId = null
                onRename(teacher.id, name)
            },
            onDismiss = { renamingId = null }
        )
    }
}

// Teachers of one chapter, chosen among those of the course
@Composable
fun AssignTeachersDialog(
    chapterTitle: String,
    teachers: List<Teacher>,
    selectedIds: List<String>,
    onConfirm: (teacherIds: List<String>) -> Unit,
    onManageTeachers: () -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(selectedIds.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.chapter_teachers_title, chapterTitle)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (teachers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.chapter_teachers_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                teachers.forEach { teacher ->
                    val checked = teacher.id in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = checked,
                                role = Role.Checkbox,
                                onValueChange = { selected = if (it) selected + teacher.id else selected - teacher.id }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Text(
                            text = teacher.name,
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                TextButton(onClick = onManageTeachers) {
                    Text(text = stringResource(R.string.teachers_manage))
                }
            }
        },
        confirmButton = {
            // Keeps the order of the course
            TextButton(onClick = { onConfirm(teachers.map { it.id }.filter { it in selected }) }) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}
