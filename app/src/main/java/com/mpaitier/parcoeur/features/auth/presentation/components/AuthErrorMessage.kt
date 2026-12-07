package com.mpaitier.parcoeur.features.auth.presentation.components

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException

// Error of a failed Result returned by the auth use cases
fun Result<*>.authErrorOrNull(): AuthError? = exceptionOrNull()?.let {
    (it as? AuthException)?.error
        ?: AuthError.UNKNOWN
}

@Composable
fun AuthErrorMessage(@StringRes message: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(message),
        modifier = modifier,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium
    )
}

@StringRes
fun AuthError.messageRes(): Int = when (this) {
    AuthError.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
    AuthError.INVALID_EMAIL -> R.string.auth_error_invalid_email
    AuthError.EMAIL_ALREADY_USED -> R.string.auth_error_email_already_used
    AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
    AuthError.TOO_MANY_REQUESTS -> R.string.auth_error_too_many_requests
    AuthError.NETWORK -> R.string.auth_error_network
    AuthError.UNKNOWN -> R.string.auth_error_unknown
}
