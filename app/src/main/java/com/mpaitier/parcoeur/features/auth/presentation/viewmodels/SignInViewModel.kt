package com.mpaitier.parcoeur.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.usecases.SendPasswordResetUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.SignInWithEmailUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.SignInWithGoogleUseCase
import com.mpaitier.parcoeur.features.auth.presentation.components.authErrorOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    // Address the reset email was sent to, shown under the form
    val resetEmailSentTo: String? = null
)

// No navigation here: once signed in, the app leaves this screen on its own
// because it follows the current user (see AppNavHost)
class SignInViewModel(
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(SignInUiState())
    val state: StateFlow<SignInUiState> = _state.asStateFlow()

    fun onEmailChange(email: String) = _state.update { it.copy(email = email, error = null) }

    fun onPasswordChange(password: String) = _state.update { it.copy(password = password, error = null) }

    fun signIn() = submit {
        val current = _state.value
        signInWithEmailUseCase(current.email, current.password)
    }

    fun onGoogleToken(idToken: String) = submit { signInWithGoogleUseCase(idToken) }

    fun onGoogleError() = _state.update { it.copy(error = AuthError.UNKNOWN) }

    fun sendPasswordReset() = submit {
        val email = _state.value.email
        sendPasswordResetUseCase(email).onSuccess {
            _state.update { it.copy(resetEmailSentTo = email.trim()) }
        }
    }

    // One request at a time: the buttons are disabled while it runs
    private fun submit(action: suspend () -> Result<*>) {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, error = null, resetEmailSentTo = null) }
        viewModelScope.launch {
            val result = action()
            _state.update { it.copy(isLoading = false, error = result.authErrorOrNull()) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.authRepository
                SignInViewModel(
                    signInWithEmailUseCase = SignInWithEmailUseCase(repository),
                    signInWithGoogleUseCase = SignInWithGoogleUseCase(repository),
                    sendPasswordResetUseCase = SendPasswordResetUseCase(repository)
                )
            }
        }
    }
}
