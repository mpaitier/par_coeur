package com.mpaitier.parcoeur.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.account.domain.usecases.ObserveProfileSetupUseCase
import com.mpaitier.parcoeur.features.auth.domain.usecases.ObserveCurrentUserUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.ObserveTermsAcceptanceUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

enum class SessionState {
    // Before the first value: avoids showing the sign in screen for a frame
    // when someone is already signed in
    LOADING,
    SIGNED_OUT,
    SIGNED_IN
}

// Tells the navigation which part of the app to show
class SessionViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    observeProfileSetupUseCase: ObserveProfileSetupUseCase,
    observeTermsAcceptanceUseCase: ObserveTermsAcceptanceUseCase
) : ViewModel() {
    val session: StateFlow<SessionState> = observeCurrentUserUseCase()
        .map { user -> if (user == null) SessionState.SIGNED_OUT else SessionState.SIGNED_IN }
        .stateInViewModel(viewModelScope, SessionState.LOADING)

    // true when the profile step comes before the app, null while unknown
    val needsProfileSetup: StateFlow<Boolean?> = observeProfileSetupUseCase().stateInViewModel(viewModelScope, null)

    // true when the terms of use must be accepted first, null while unknown
    val needsTermsAcceptance: StateFlow<Boolean?> =
        observeTermsAcceptanceUseCase().stateInViewModel(viewModelScope, null)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SessionViewModel(
                    observeCurrentUserUseCase = ObserveCurrentUserUseCase(AppContainer.authRepository),
                    observeProfileSetupUseCase = ObserveProfileSetupUseCase(AppContainer.profileRepository),
                    observeTermsAcceptanceUseCase = ObserveTermsAcceptanceUseCase(AppContainer.termsRepository)
                )
            }
        }
    }
}
