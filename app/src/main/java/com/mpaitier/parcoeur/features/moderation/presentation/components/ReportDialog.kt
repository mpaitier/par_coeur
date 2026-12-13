package com.mpaitier.parcoeur.features.moderation.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.moderation.domain.entities.MAX_REPORT_COMMENT_LENGTH
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget

// Asks why a library result or its author is reported. subject is the title
// of the result or the username of the author, shown under the title.
@Composable
fun ReportDialog(
    target: ReportTarget,
    subject: String,
    onConfirm: (reason: ReportReason, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by rememberSaveable { mutableStateOf<ReportReason?>(null) }
    var comment by rememberSaveable { mutableStateOf("") }
    // OTHER says nothing on its own: it needs a comment
    val commentRequired = reason == ReportReason.OTHER
    val canSend = reason != null && (!commentRequired || comment.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    when (target) {
                        ReportTarget.CONTENT -> R.string.report_content
                        ReportTarget.AUTHOR -> R.string.report_author_title
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.report_reason_question),
                    style = MaterialTheme.typography.bodyMedium
                )
                Column(modifier = Modifier.selectableGroup()) {
                    ReportReason.entries.forEach { option ->
                        ReasonRow(
                            label = stringResource(reasonLabel(option)),
                            selected = reason == option,
                            onClick = { reason = option }
                        )
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it.take(MAX_REPORT_COMMENT_LENGTH) },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            text = stringResource(
                                if (commentRequired) R.string.report_comment_required else R.string.report_comment
                            )
                        )
                    },
                    supportingText = { Text(text = "${comment.length} / $MAX_REPORT_COMMENT_LENGTH") },
                    minLines = 2,
                    maxLines = 5
                )
                Text(
                    text = stringResource(R.string.report_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { reason?.let { onConfirm(it, comment) } }, enabled = canSend) {
                Text(text = stringResource(R.string.report_send))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun ReasonRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@StringRes
private fun reasonLabel(reason: ReportReason): Int = when (reason) {
    ReportReason.INAPPROPRIATE -> R.string.report_reason_inappropriate
    ReportReason.HARASSMENT -> R.string.report_reason_harassment
    ReportReason.PERSONAL_DATA -> R.string.report_reason_personal_data
    ReportReason.COPYRIGHT -> R.string.report_reason_copyright
    ReportReason.SPAM -> R.string.report_reason_spam
    ReportReason.OTHER -> R.string.report_reason_other
}
