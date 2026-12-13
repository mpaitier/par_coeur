package com.mpaitier.parcoeur.features.moderation.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.auth.domain.usecases.SignOutUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.AcceptTermsUseCase
import kotlinx.coroutines.launch

// The navigation leaves the terms once they are accepted, or once signed out
class TermsViewModel(private val acceptTermsUseCase: AcceptTermsUseCase, private val signOutUseCase: SignOutUseCase) :
    ViewModel() {
    fun accept() {
        viewModelScope.launch { acceptTermsUseCase() }
    }

    fun signOut() {
        viewModelScope.launch { signOutUseCase() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TermsViewModel(
                    acceptTermsUseCase = AcceptTermsUseCase(AppContainer.termsRepository),
                    signOutUseCase = SignOutUseCase(AppContainer.authRepository)
                )
            }
        }
    }
}
