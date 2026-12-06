package com.mpaitier.parcoeur.features.definition.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.mpaitier.parcoeur.R

// Creates or edits a definition. A tap outside does not close it, so typed text is not lost.
@Composable
fun DefinitionDialog(
    title: String,
    confirmLabel: String,
    onConfirm: (term: String, content: String) -> Unit,
    onDismiss: () -> Unit,
    initialTerm: String = "",
    initialContent: String = ""
) {
    var term by rememberSaveable { mutableStateOf(initialTerm) }
    var content by rememberSaveable { mutableStateOf(initialContent) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.definition_term_label)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.definition_content_label)) },
                    minLines = 3,
                    maxLines = 8
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(term.trim(), content.trim()) },
                enabled = term.isNotBlank() && content.isNotBlank()
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
        properties = DialogProperties(dismissOnClickOutside = false)
    )
}
