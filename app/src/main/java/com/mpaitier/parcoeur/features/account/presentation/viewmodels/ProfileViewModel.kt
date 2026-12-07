package com.mpaitier.parcoeur.features.account.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository
import com.mpaitier.parcoeur.features.account.domain.usecases.GetProfileUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.SaveProfileUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.SuggestSchoolsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// schoolSuggestions are the known schools matching what is typed in the school field
data class ProfileUiState(
    val school: String = "",
    val promo: String = "",
    val saved: Profile = Profile(),
    val schoolSuggestions: List<String> = emptyList()
) {
    // The save button is only enabled when something changed
    val hasChanges: Boolean get() = Profile(school.trim(), promo.trim()) != saved
}

class ProfileViewModel(
    getProfileUseCase: GetProfileUseCase,
    schoolRepository: SchoolRepository,
    private val suggestSchoolsUseCase: SuggestSchoolsUseCase,
    private val saveProfileUseCase: SaveProfileUseCase
) : ViewModel() {
    private val fields = MutableStateFlow(ProfileUiState())

    val state: StateFlow<ProfileUiState> = combine(fields, schoolRepository.schools) { current, schools ->
        current.copy(schoolSuggestions = suggestSchoolsUseCase(schools, current.school))
    }.stateInViewModel(viewModelScope, ProfileUiState())

    init {
        viewModelScope.launch {
            getProfileUseCase().collect { profile ->
                fields.update { current ->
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

    fun onSchoolChange(school: String) = fields.update { it.copy(school = school) }

    fun onPromoChange(promo: String) = fields.update { it.copy(promo = promo) }

    fun save() {
        val current = fields.value
        viewModelScope.launch { saveProfileUseCase(current.school, current.promo) }
    }

    // Saves an empty profile: the profile step is not offered again
    fun skip() {
        viewModelScope.launch { saveProfileUseCase(school = "", promo = "") }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.profileRepository
                ProfileViewModel(
                    getProfileUseCase = GetProfileUseCase(repository),
                    schoolRepository = AppContainer.schoolRepository,
                    suggestSchoolsUseCase = SuggestSchoolsUseCase(),
                    saveProfileUseCase = SaveProfileUseCase(repository, AppContainer.schoolRepository)
                )
            }
        }
    }
}
