package com.mpaitier.parcoeur.features.auth.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import com.mpaitier.parcoeur.features.auth.presentation.components.GoogleSignInButton
import com.mpaitier.parcoeur.features.auth.presentation.components.PasswordField
import com.mpaitier.parcoeur.features.auth.presentation.components.messageRes
import com.mpaitier.parcoeur.features.auth.presentation.viewmodels.SignInUiState
import com.mpaitier.parcoeur.features.auth.presentation.viewmodels.SignInViewModel

@Composable
fun SignInScreen(onSignUpClick: () -> Unit, viewModel: SignInViewModel = viewModel(factory = SignInViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SignInContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSignIn = viewModel::signIn,
        onForgotPassword = viewModel::sendPasswordReset,
        onGoogleToken = viewModel::onGoogleToken,
        onGoogleError = viewModel::onGoogleError,
        onSignUpClick = onSignUpClick
    )
}

@Composable
private fun SignInContent(
    state: SignInUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogleToken: (String) -> Unit,
    onGoogleError: () -> Unit,
    onSignUpClick: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(bottom = 24.dp),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            EmailField(value = state.email, onValueChange = onEmailChange, enabled = !state.isLoading)
            PasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.auth_password),
                enabled = !state.isLoading,
                onDone = onSignIn
            )
            state.error?.let { AuthErrorMessage(message = it.messageRes()) }
            state.resetEmailSentTo?.let {
                Text(
                    text = stringResource(R.string.auth_reset_sent, it),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(onClick = onSignIn, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(text = stringResource(R.string.auth_sign_in))
                }
            }
            TextButton(onClick = onForgotPassword, enabled = !state.isLoading) {
                Text(text = stringResource(R.string.auth_forgot_password))
            }
            OrSeparator()
            GoogleSignInButton(onToken = onGoogleToken, onError = onGoogleError, enabled = !state.isLoading)
            TextButton(onClick = onSignUpClick, enabled = !state.isLoading) {
                Text(text = stringResource(R.string.auth_go_to_sign_up))
            }
        }
    }
}

@Composable
private fun OrSeparator() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.auth_or),
            modifier = Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    ParCoeurTheme {
        SignInContent(
            state = SignInUiState(email = "me@example.com"),
            onEmailChange = {},
            onPasswordChange = {},
            onSignIn = {},
            onForgotPassword = {},
            onGoogleToken = {},
            onGoogleError = {},
            onSignUpClick = {}
        )
    }
}
