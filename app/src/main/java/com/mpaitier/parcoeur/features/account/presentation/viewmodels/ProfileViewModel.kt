package com.mpaitier.parcoeur.features.account.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.usecases.GetProfileUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.SaveProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(val school: String = "", val promo: String = "", val saved: Profile = Profile()) {
    // The save button is only enabled when something changed
    val hasChanges: Boolean get() = Profile(school.trim(), promo.trim()) != saved
}

class ProfileViewModel(getProfileUseCase: GetProfileUseCase, private val saveProfileUseCase: SaveProfileUseCase) :
    ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getProfileUseCase().collect { profile ->
                _state.update { current ->
                    // Keeps what the user is typing; fills the fields otherwise
                    if (current.hasChanges) {
                        current.copy(saved = profile)
                    } else {
                        ProfileUiState(school = profile.school, promo = profile.promo, saved = profile)
                    }
                }
            }
        }
    }

    fun onSchoolChange(school: String) = _state.update { it.copy(school = school) }

    fun onPromoChange(promo: String) = _state.update { it.copy(promo = promo) }

    fun save() {
        val current = _state.value
        viewModelScope.launch { saveProfileUseCase(current.school, current.promo) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.profileRepository
                ProfileViewModel(
                    getProfileUseCase = GetProfileUseCase(repository),
                    saveProfileUseCase = SaveProfileUseCase(repository)
                )
            }
        }
    }
}
