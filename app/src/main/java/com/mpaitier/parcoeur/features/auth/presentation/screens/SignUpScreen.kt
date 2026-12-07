package com.mpaitier.parcoeur.features.auth.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.mpaitier.parcoeur.features.auth.presentation.components.AuthErrorMessage
import com.mpaitier.parcoeur.features.auth.presentation.components.EmailField
import com.mpaitier.parcoeur.features.auth.presentation.components.PasswordField
import com.mpaitier.parcoeur.features.auth.presentation.components.messageRes
import com.mpaitier.parcoeur.features.auth.presentation.viewmodels.SignUpUiState
import com.mpaitier.parcoeur.features.auth.presentation.viewmodels.SignUpViewModel
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

@Composable
fun SignUpScreen(onBack: () -> Unit, viewModel: SignUpViewModel = viewModel(factory = SignUpViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SignUpContent(
        state = state,
        onBack = onBack,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmationChange = viewModel::onConfirmationChange,
        onSignUp = viewModel::signUp
    )
}

@Composable
private fun SignUpContent(
    state: SignUpUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmationChange: (String) -> Unit,
    onSignUp: () -> Unit
) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.auth_sign_up_title), onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EmailField(value = state.email, onValueChange = onEmailChange, enabled = !state.isLoading)
            PasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.auth_password),
                enabled = !state.isLoading,
                supportingText = stringResource(R.string.auth_password_rule)
            )
            PasswordField(
                value = state.confirmation,
                onValueChange = onConfirmationChange,
                label = stringResource(R.string.auth_password_confirmation),
                enabled = !state.isLoading,
                supportingText = if (state.passwordsMismatch) {
                    stringResource(R.string.auth_error_passwords_mismatch)
                } else {
                    null
                },
                isError = state.passwordsMismatch,
                onDone = onSignUp
            )
            state.error?.let { AuthErrorMessage(message = it.messageRes()) }
            Text(
                text = stringResource(R.string.auth_verification_info),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onSignUp, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(text = stringResource(R.string.auth_sign_up))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignUpPreview() {
    ParCoeurTheme {
        SignUpContent(
            state = SignUpUiState(email = "me@example.com", passwordsMismatch = true),
            onBack = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmationChange = {},
            onSignUp = {}
        )
    }
}
