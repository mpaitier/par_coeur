package com.mpaitier.parcoeur.features.account.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.AccountViewModel
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsInfo
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsSection
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsTabContent

@Composable
fun AccountTab(
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = viewModel(factory = AccountViewModel.Factory)
) {
    val user by viewModel.user.collectAsStateWithLifecycle()

    SettingsTabContent(modifier = modifier) {
        SettingsSection(title = stringResource(R.string.account_connection)) {
            Column {
                Text(
                    text = stringResource(R.string.account_signed_in_with),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = user?.email.orEmpty(), style = MaterialTheme.typography.bodyLarge)
            }
            OutlinedButton(onClick = viewModel::signOut, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.settings_sign_out))
            }
            SettingsInfo(text = stringResource(R.string.account_sign_out_info))
        }
    }
}
