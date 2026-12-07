package com.mpaitier.parcoeur.features.account.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.AccountMessage
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.AccountUiState
import com.mpaitier.parcoeur.features.account.presentation.viewmodels.AccountViewModel
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.presentation.components.AuthErrorMessage
import com.mpaitier.parcoeur.features.auth.presentation.components.messageRes
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsInfo
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsSection
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsTabContent

private enum class AccountDialog { NONE, SET_PASSWORD, DELETE }

@Composable
fun AccountTab(
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = viewModel(factory = AccountViewModel.Factory)
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var dialog by rememberSaveable { mutableStateOf(AccountDialog.NONE) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    // The password dialog closes once the password is saved
    LaunchedEffect(state.message) {
        if (state.message == AccountMessage.PASSWORD_SET) dialog = AccountDialog.NONE
    }

    val currentUser = user ?: return
    val openDialog = { target: AccountDialog ->
        viewModel.clearFeedback()
        dialog = target
    }

    SettingsTabContent(modifier = modifier) {
        EmailSection(
            user = currentUser,
            state = state.takeIf { dialog == AccountDialog.NONE },
            onResendVerification = viewModel::resendVerification
        )
        PasswordSection(
            user = currentUser,
            state = state.takeIf { dialog == AccountDialog.NONE },
            onSetPassword = { openDialog(AccountDialog.SET_PASSWORD) },
            onSendPasswordEmail = viewModel::sendPasswordChangeEmail
        )
        SettingsSection(title = stringResource(R.string.account_connection)) {
            OutlinedButton(onClick = viewModel::signOut, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.settings_sign_out))
            }
            SettingsInfo(text = stringResource(R.string.account_sign_out_info))
        }
        SettingsSection(title = stringResource(R.string.account_delete_section)) {
            SettingsInfo(text = stringResource(R.string.account_delete_warning))
            TextButton(
                onClick = { openDialog(AccountDialog.DELETE) },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text(text = stringResource(R.string.account_delete))
            }
        }
    }

    when (dialog) {
        AccountDialog.NONE -> Unit

        AccountDialog.SET_PASSWORD -> SetPasswordDialog(
            state = state,
            onConfirm = viewModel::linkPassword,
            onDismiss = { dialog = AccountDialog.NONE }
        )

        AccountDialog.DELETE -> DeleteAccountDialog(
            state = state,
            hasPassword = currentUser.hasPassword,
            onDelete = viewModel::deleteAccount,
            onGoogleError = viewModel::onGoogleError,
            onDismiss = { dialog = AccountDialog.NONE }
        )
    }
}

// state is null while a dialog is open: its feedback is shown in the dialog
@Composable
private fun EmailSection(user: User, state: AccountUiState?, onResendVerification: () -> Unit) {
    SettingsSection(title = stringResource(R.string.account_email)) {
        Column {
            Text(
                text = stringResource(R.string.account_signed_in_with),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = user.email.orEmpty(), style = MaterialTheme.typography.bodyLarge)
        }
        if (user.isEmailVerified) {
            Text(
                text = stringResource(R.string.account_email_verified),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Text(
                text = stringResource(R.string.account_email_not_verified),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            OutlinedButton(
                onClick = onResendVerification,
                enabled = state?.isWorking == false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.account_resend_verification))
            }
            Feedback(
                state = state,
                success = AccountMessage.VERIFICATION_SENT,
                successText = R.string.account_verification_sent
            )
        }
    }
}

@Composable
private fun PasswordSection(
    user: User,
    state: AccountUiState?,
    onSetPassword: () -> Unit,
    onSendPasswordEmail: () -> Unit
) {
    SettingsSection(title = stringResource(R.string.auth_password)) {
        if (user.hasPassword) {
            Text(text = stringResource(R.string.account_password_set), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = onSendPasswordEmail,
                enabled = state?.isWorking == false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.account_change_password))
            }
            Feedback(
                state = state,
                success = AccountMessage.PASSWORD_EMAIL_SENT,
                successText = R.string.account_password_email_sent
            )
        } else {
            Text(text = stringResource(R.string.account_no_password), style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onSetPassword, enabled = state?.isWorking == false, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.account_set_password))
            }
            Feedback(
                state = state,
                success = AccountMessage.PASSWORD_SET,
                successText = R.string.account_password_saved
            )
        }
    }
}

// Result of the last action of a section: its confirmation or its error
@Composable
private fun Feedback(state: AccountUiState?, success: AccountMessage, @StringRes successText: Int) {
    when {
        state == null || state.action != success -> Unit
        state.message == success -> SettingsInfo(text = stringResource(successText))
        state.error != null -> AuthErrorMessage(message = state.error.messageRes())
    }
}
