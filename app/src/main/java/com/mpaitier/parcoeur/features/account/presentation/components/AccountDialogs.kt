package com.mpaitier.parcoeur.features.account.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.AccountUiState
import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import com.mpaitier.parcoeur.features.auth.presentation.components.AuthErrorMessage
import com.mpaitier.parcoeur.features.auth.presentation.components.GoogleSignInButton
import com.mpaitier.parcoeur.features.auth.presentation.components.PasswordField
import com.mpaitier.parcoeur.features.auth.presentation.components.messageRes

// Adds a password to an account created with Google
@Composable
fun SetPasswordDialog(
    state: AccountUiState,
    onConfirm: (password: String, confirmation: String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }
    var confirmation by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.account_set_password)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = stringResource(R.string.auth_password),
                    enabled = !state.isWorking,
                    supportingText = stringResource(R.string.auth_password_rule)
                )
                PasswordField(
                    value = confirmation,
                    onValueChange = { confirmation = it },
                    label = stringResource(R.string.auth_password_confirmation),
                    enabled = !state.isWorking,
                    supportingText = if (state.passwordsMismatch) {
                        stringResource(R.string.auth_error_passwords_mismatch)
                    } else {
                        null
                    },
                    isError = state.passwordsMismatch,
                    onDone = { onConfirm(password, confirmation) }
                )
                state.error?.let { AuthErrorMessage(message = it.messageRes()) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password, confirmation) }, enabled = !state.isWorking) {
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

// Asks the password again, or Google for an account without password,
// because Firebase only deletes an account after a recent sign in
@Composable
fun DeleteAccountDialog(
    state: AccountUiState,
    hasPassword: Boolean,
    onDelete: (Reauthentication) -> Unit,
    onGoogleError: () -> Unit,
    onDismiss: () -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.account_delete_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = stringResource(R.string.account_delete_warning))
                if (hasPassword) {
                    PasswordField(
                        value = password,
                        onValueChange = { password = it },
                        label = stringResource(R.string.auth_password),
                        enabled = !state.isWorking,
                        onDone = { onDelete(Reauthentication.Password(password)) }
                    )
                } else {
                    Text(
                        text = stringResource(R.string.account_delete_google),
                        style = MaterialTheme.typography.bodySmall
                    )
                    GoogleSignInButton(
                        onToken = { onDelete(Reauthentication.Google(it)) },
                        onError = onGoogleError,
                        enabled = !state.isWorking
                    )
                }
                state.error?.let { AuthErrorMessage(message = it.messageRes()) }
            }
        },
        confirmButton = {
            if (hasPassword) {
                TextButton(
                    onClick = { onDelete(Reauthentication.Password(password)) },
                    enabled = !state.isWorking && password.isNotEmpty(),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(text = stringResource(R.string.action_delete))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}
