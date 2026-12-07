package com.mpaitier.parcoeur.features.account.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.ProfileViewModel
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsInfo
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsSection
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsTabContent

@Composable
fun ProfileTab(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsTabContent(modifier = modifier) {
        SettingsSection(title = stringResource(R.string.profile_studies)) {
            OutlinedTextField(
                value = state.school,
                onValueChange = viewModel::onSchoolChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.profile_school)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )
            OutlinedTextField(
                value = state.promo,
                onValueChange = viewModel::onPromoChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.profile_promo)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            Button(onClick = viewModel::save, enabled = state.hasChanges, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.action_save))
            }
            SettingsInfo(text = stringResource(R.string.profile_info))
        }
    }
}
