package com.mpaitier.parcoeur.features.feedback.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.feedback.domain.entities.FeedbackType
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_LENGTH
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_SUBJECT_LENGTH
import com.mpaitier.parcoeur.features.feedback.presentation.viewmodels.FeedbackUiState
import com.mpaitier.parcoeur.features.feedback.presentation.viewmodels.FeedbackViewModel
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsInfo
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsSection
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsTabContent

// Same address as in the terms of use and the privacy policy
private const val CONTACT_EMAIL = "mpaitier.apps@gmail.com"

// Report a bug or suggest an idea, and the version of the app
@Composable
fun HelpTab(
    modifier: Modifier = Modifier,
    viewModel: FeedbackViewModel = viewModel(factory = FeedbackViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val email by viewModel.email.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    SettingsTabContent(modifier = modifier) {
        SettingsSection(title = stringResource(R.string.help_feedback_section)) {
            FeedbackForm(
                state = state,
                email = email,
                onTypeChange = viewModel::onTypeChange,
                onSubjectChange = viewModel::onSubjectChange,
                onMessageChange = viewModel::onMessageChange,
                onAllowContactChange = viewModel::onAllowContactChange,
                onSend = viewModel::send
            )
        }
        SettingsSection(title = stringResource(R.string.help_about_section)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.help_version, viewModel.appVersion),
                    style = MaterialTheme.typography.bodyLarge
                )
                OutlinedButton(
                    onClick = { uriHandler.openUri("mailto:$CONTACT_EMAIL") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.help_write_to, CONTACT_EMAIL))
                }
            }
        }
    }
}

@Composable
private fun FeedbackForm(
    state: FeedbackUiState,
    email: String?,
    onTypeChange: (FeedbackType) -> Unit,
    onSubjectChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onAllowContactChange: (Boolean) -> Unit,
    onSend: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.type == FeedbackType.BUG,
                onClick = { onTypeChange(FeedbackType.BUG) },
                label = { Text(text = stringResource(R.string.help_type_bug)) }
            )
            FilterChip(
                selected = state.type == FeedbackType.IDEA,
                onClick = { onTypeChange(FeedbackType.IDEA) },
                label = { Text(text = stringResource(R.string.help_type_idea)) }
            )
        }
        OutlinedTextField(
            value = state.subject,
            onValueChange = onSubjectChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.help_subject)) },
            supportingText = { Text(text = "${state.subject.length} / $MAX_FEEDBACK_SUBJECT_LENGTH") },
            singleLine = true
        )
        OutlinedTextField(
            value = state.message,
            onValueChange = onMessageChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    text = stringResource(
                        if (state.type == FeedbackType.BUG) R.string.help_message_bug else R.string.help_message_idea
                    )
                )
            },
            supportingText = { Text(text = "${state.message.length} / $MAX_FEEDBACK_LENGTH") },
            minLines = 4,
            maxLines = 10
        )
        // Without an address on the account (rare), nobody can be contacted back
        if (email != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = state.allowContact,
                        onValueChange = onAllowContactChange,
                        role = Role.Checkbox
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = state.allowContact, onCheckedChange = null)
                Text(
                    text = stringResource(R.string.help_allow_contact, email),
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        SettingsInfo(text = stringResource(R.string.help_device_info))
        Button(
            onClick = onSend,
            enabled = state.subject.isNotBlank() && state.message.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.help_send))
        }
        if (state.sent) {
            Text(
                text = stringResource(R.string.help_sent),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (state.failed) {
            Text(
                text = stringResource(R.string.help_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
