package com.mpaitier.parcoeur.features.account.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
        SettingsSection(title = stringResource(R.string.profile_section)) {
            ProfileFields(
                username = state.username,
                usernameError = state.usernameError,
                onUsernameChange = viewModel::onUsernameChange,
                school = state.school,
                promo = state.promo,
                schoolSuggestions = state.schoolSuggestions,
                onSchoolChange = viewModel::onSchoolChange,
                onPromoChange = viewModel::onPromoChange
            )
            Button(onClick = viewModel::save, enabled = state.canSave, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.action_save))
            }
            SettingsInfo(text = stringResource(R.string.profile_info))
        }
    }
}
