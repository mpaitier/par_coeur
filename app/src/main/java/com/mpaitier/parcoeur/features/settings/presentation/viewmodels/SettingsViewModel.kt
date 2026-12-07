package com.mpaitier.parcoeur.features.settings.presentation.viewmodels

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
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import com.mpaitier.parcoeur.features.settings.domain.usecases.GetSettingsUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.SetNotificationsEnabledUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.SetThemeModeUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    getSettingsUseCase: GetSettingsUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase,
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {
    val settings: StateFlow<AppSettings> = getSettingsUseCase().stateInViewModel(viewModelScope, AppSettings())

    val user: StateFlow<User?> = observeCurrentUserUseCase().stateInViewModel(viewModelScope, null)

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { setThemeModeUseCase(themeMode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { setNotificationsEnabledUseCase(enabled) }
    }

    // The navigation goes back to the sign in screen by itself
    fun signOut() {
        viewModelScope.launch { signOutUseCase() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.settingsRepository
                val authRepository = AppContainer.authRepository
                SettingsViewModel(
                    getSettingsUseCase = GetSettingsUseCase(repository),
                    setThemeModeUseCase = SetThemeModeUseCase(repository),
                    setNotificationsEnabledUseCase = SetNotificationsEnabledUseCase(repository),
                    observeCurrentUserUseCase = ObserveCurrentUserUseCase(authRepository),
                    signOutUseCase = SignOutUseCase(authRepository)
                )
            }
        }
    }
}
