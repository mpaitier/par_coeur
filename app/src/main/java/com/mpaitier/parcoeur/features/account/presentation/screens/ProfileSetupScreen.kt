package com.mpaitier.parcoeur.features.account.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.account.presentation.components.ProfileFields
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.ProfileUiState
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.ProfileViewModel
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Last page after an account is created, also shown to the accounts created
// before usernames existed: a username, required, then the school and the
// class year, both optional. The navigation leaves this screen once the
// username is reserved.
@Composable
fun ProfileSetupScreen(viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProfileSetupContent(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onSchoolChange = viewModel::onSchoolChange,
        onPromoChange = viewModel::onPromoChange,
        onDone = viewModel::save
    )
}

@Composable
private fun ProfileSetupContent(
    state: ProfileUiState,
    onUsernameChange: (String) -> Unit,
    onSchoolChange: (String) -> Unit,
    onPromoChange: (String) -> Unit,
    onDone: () -> Unit
) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.profile_setup_title)) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_setup_intro),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.profile_setup_optional),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ProfileFields(
                username = state.username,
                usernameError = state.usernameError,
                onUsernameChange = onUsernameChange,
                school = state.school,
                promo = state.promo,
                schoolSuggestions = state.schoolSuggestions,
                onSchoolChange = onSchoolChange,
                onPromoChange = onPromoChange
            )
            Button(
                onClick = onDone,
                enabled = state.username.isNotBlank() && !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.profile_setup_done))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileSetupPreview() {
    ParCoeurTheme {
        ProfileSetupContent(
            state = ProfileUiState(
                username = "Mathias",
                school = "ISEN",
                schoolSuggestions = listOf("ISEN Nantes", "ISEN Toulon")
            ),
            onUsernameChange = {},
            onSchoolChange = {},
            onPromoChange = {},
            onDone = {}
        )
    }
}
