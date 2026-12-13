package com.mpaitier.parcoeur.features.moderation.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser
import com.mpaitier.parcoeur.features.moderation.presentation.viewmodels.BlockedUsersViewModel
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsInfo
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsSection
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsTabContent

// Published with the code, readable without an account
private const val PRIVACY_POLICY_URL = "https://github.com/mpaitier/par_coeur/blob/main/docs/confidentialite.md"

// Blocked authors, and the terms of use and the privacy policy
@Composable
fun PrivacyTab(
    onTermsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BlockedUsersViewModel = viewModel(factory = BlockedUsersViewModel.Factory)
) {
    val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    SettingsTabContent(modifier = modifier) {
        SettingsSection(title = stringResource(R.string.privacy_blocked_section)) {
            if (blockedUsers.isEmpty()) {
                SettingsInfo(text = stringResource(R.string.privacy_blocked_empty))
            } else {
                blockedUsers.forEach { user ->
                    BlockedUserRow(user = user, onUnblock = { viewModel.unblock(user.userId) })
                }
                SettingsInfo(text = stringResource(R.string.privacy_blocked_info))
            }
        }
        SettingsSection(title = stringResource(R.string.privacy_documents_section)) {
            OutlinedButton(onClick = onTermsClick, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.terms_title))
            }
            OutlinedButton(
                onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.privacy_policy))
            }
        }
    }
}

@Composable
private fun BlockedUserRow(user: BlockedUser, onUnblock: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = user.username.ifBlank { stringResource(R.string.privacy_unknown_author) },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )
        TextButton(onClick = onUnblock) {
            Text(text = stringResource(R.string.privacy_unblock))
        }
    }
}
