package com.mpaitier.parcoeur.features.account.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.account.domain.usecases.DeleteAccountUseCase
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.domain.usecases.LinkPasswordUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.ObserveCurrentUserUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.RefreshUserUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.SendEmailVerificationUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.SendPasswordResetUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.SignOutUseCase
import com.mpaitier.parcoeur.features.auth.presentation.components.authErrorOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Confirmation of the last action that went well
enum class AccountMessage {
    VERIFICATION_SENT,
    PASSWORD_EMAIL_SENT,
    PASSWORD_SET
}

data class AccountUiState(
    val isWorking: Boolean = false,
    // Last action started, named after its confirmation: tells which section shows the result
    val action: AccountMessage? = null,
    val error: AuthError? = null,
    val passwordsMismatch: Boolean = false,
    val message: AccountMessage? = null
)

// Account tab of the settings. After a sign out or a deletion, the navigation
// goes back to the sign in screen by itself.
class AccountViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val refreshUserUseCase: RefreshUserUseCase,
    private val sendEmailVerificationUseCase: SendEmailVerificationUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase,
    private val linkPasswordUseCase: LinkPasswordUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase
) : ViewModel() {
    val user: StateFlow<User?> = observeCurrentUserUseCase().stateInViewModel(viewModelScope, null)

    private val _state = MutableStateFlow(AccountUiState())
    val state: StateFlow<AccountUiState> = _state.asStateFlow()

    // The email may have been verified in the meantime, from the link of the email
    fun refresh() {
        viewModelScope.launch { refreshUserUseCase() }
    }

    fun resendVerification() = perform(onSuccess = AccountMessage.VERIFICATION_SENT) { sendEmailVerificationUseCase() }

    fun sendPasswordChangeEmail() = perform(onSuccess = AccountMessage.PASSWORD_EMAIL_SENT) {
        sendPasswordResetUseCase(user.value?.email.orEmpty())
    }

    fun linkPassword(password: String, confirmation: String) {
        if (password != confirmation) {
            _state.update { it.copy(passwordsMismatch = true, error = null) }
            return
        }
        perform(onSuccess = AccountMessage.PASSWORD_SET) { linkPasswordUseCase(password) }
    }

    fun deleteAccount(reauthentication: Reauthentication) = perform { deleteAccountUseCase(reauthentication) }

    fun onGoogleError() = _state.update { it.copy(error = AuthError.UNKNOWN) }

    // Called when a dialog opens, so it does not show the result of a previous action
    fun clearFeedback() = _state.update { AccountUiState(isWorking = it.isWorking) }

    fun signOut() {
        viewModelScope.launch { signOutUseCase() }
    }

    // One action at a time: the buttons are disabled while it runs
    private fun perform(onSuccess: AccountMessage? = null, action: suspend () -> Result<*>) {
        if (_state.value.isWorking) return
        _state.update { AccountUiState(isWorking = true, action = onSuccess) }
        viewModelScope.launch {
            val result = action()
            _state.update {
                it.copy(
                    isWorking = false,
                    error = result.authErrorOrNull(),
                    message = if (result.isSuccess) onSuccess else null
                )
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.authRepository
                AccountViewModel(
                    observeCurrentUserUseCase = ObserveCurrentUserUseCase(repository),
                    refreshUserUseCase = RefreshUserUseCase(repository),
                    sendEmailVerificationUseCase = SendEmailVerificationUseCase(repository),
                    sendPasswordResetUseCase = SendPasswordResetUseCase(repository),
                    linkPasswordUseCase = LinkPasswordUseCase(repository),
                    signOutUseCase = SignOutUseCase(repository),
                    deleteAccountUseCase = DeleteAccountUseCase(repository, AppContainer.userDataRepository)
                )
            }
        }
    }
}
