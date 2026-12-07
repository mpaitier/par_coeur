package com.mpaitier.parcoeur.features.account.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.domain.usecases.ObserveCurrentUserUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.SignOutUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Account tab of the settings
class AccountViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {
    val user: StateFlow<User?> = observeCurrentUserUseCase().stateInViewModel(viewModelScope, null)

    // The navigation goes back to the sign in screen by itself
    fun signOut() {
        viewModelScope.launch { signOutUseCase() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.authRepository
                AccountViewModel(
                    observeCurrentUserUseCase = ObserveCurrentUserUseCase(repository),
                    signOutUseCase = SignOutUseCase(repository)
                )
            }
        }
    }
}
