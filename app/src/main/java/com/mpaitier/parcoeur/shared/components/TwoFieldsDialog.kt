package com.mpaitier.parcoeur.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownTextField

private const val SECOND_FIELD_MIN_LINES = 4

// A short text and a long one edited together, such as a term and its
// definition during a correction. "Enregistrer" stays disabled while one of
// them is blank. onConfirm receives both texts, trimmed. firstIsMarkdown and
// secondIsMarkdown give a text the Markdown field and its toolbar.
@Composable
fun TwoFieldsDialog(
    title: String,
    firstLabel: String,
    initialFirst: String,
    secondLabel: String,
    initialSecond: String,
    onConfirm: (first: String, second: String) -> Unit,
    onDismiss: () -> Unit,
    secondIsMarkdown: Boolean = false,
    firstIsMarkdown: Boolean = false
) {
    var first by rememberSaveable { mutableStateOf(initialFirst) }
    var second by rememberSaveable { mutableStateOf(initialSecond) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (firstIsMarkdown) {
                    MarkdownTextField(
                        value = first,
                        onValueChange = { first = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = firstLabel
                    )
                } else {
                    OutlinedTextField(
                        value = first,
                        onValueChange = { first = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = firstLabel) }
                    )
                }
                if (secondIsMarkdown) {
                    MarkdownTextField(
                        value = second,
                        onValueChange = { second = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = secondLabel,
                        minLines = SECOND_FIELD_MIN_LINES
                    )
                } else {
                    OutlinedTextField(
                        value = second,
                        onValueChange = { second = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = secondLabel) },
                        minLines = SECOND_FIELD_MIN_LINES
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(first.trim(), second.trim()) },
                enabled = first.isNotBlank() && second.isNotBlank()
            ) {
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
