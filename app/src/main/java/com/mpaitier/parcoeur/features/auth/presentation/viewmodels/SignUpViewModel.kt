package com.mpaitier.parcoeur.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.usecases.SignUpWithEmailUseCase
import com.mpaitier.parcoeur.features.auth.presentation.components.authErrorOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignUpUiState(
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    // Checked here and not in the domain: it is only about what was typed
    val passwordsMismatch: Boolean = false
)

class SignUpViewModel(private val signUpWithEmailUseCase: SignUpWithEmailUseCase) : ViewModel() {
    private val _state = MutableStateFlow(SignUpUiState())
    val state: StateFlow<SignUpUiState> = _state.asStateFlow()

    fun onEmailChange(email: String) = _state.update { it.copy(email = email, error = null) }

    fun onPasswordChange(password: String) =
        _state.update { it.copy(password = password, error = null, passwordsMismatch = false) }

    fun onConfirmationChange(confirmation: String) =
        _state.update { it.copy(confirmation = confirmation, error = null, passwordsMismatch = false) }

    fun signUp() {
        val current = _state.value
        if (current.isLoading) return
        if (current.password != current.confirmation) {
            _state.update { it.copy(passwordsMismatch = true) }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = signUpWithEmailUseCase(current.email, current.password)
            _state.update { it.copy(isLoading = false, error = result.authErrorOrNull()) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SignUpViewModel(SignUpWithEmailUseCase(AppContainer.authRepository))
            }
        }
    }
}
