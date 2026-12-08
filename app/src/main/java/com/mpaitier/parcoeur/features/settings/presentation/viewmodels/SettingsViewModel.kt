package com.mpaitier.parcoeur.features.settings.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import com.mpaitier.parcoeur.features.settings.domain.usecases.GetSettingsUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.SetNotificationsEnabledUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.SetThemeModeUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.SetVibrationsEnabledUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    getSettingsUseCase: GetSettingsUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase,
    private val setVibrationsEnabledUseCase: SetVibrationsEnabledUseCase
) : ViewModel() {
    val settings: StateFlow<AppSettings> = getSettingsUseCase().stateInViewModel(viewModelScope, AppSettings())

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { setThemeModeUseCase(themeMode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { setNotificationsEnabledUseCase(enabled) }
    }

    fun setVibrationsEnabled(enabled: Boolean) {
        viewModelScope.launch { setVibrationsEnabledUseCase(enabled) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.settingsRepository
                SettingsViewModel(
                    getSettingsUseCase = GetSettingsUseCase(repository),
                    setThemeModeUseCase = SetThemeModeUseCase(repository),
                    setNotificationsEnabledUseCase = SetNotificationsEnabledUseCase(repository),
                    setVibrationsEnabledUseCase = SetVibrationsEnabledUseCase(repository)
                )
            }
        }
    }
}
