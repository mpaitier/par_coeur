package com.mpaitier.parcoeur.features.account.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameError
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameException
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository
import com.mpaitier.parcoeur.features.account.domain.usecases.ClaimUsernameUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.GetProfileUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.SaveProfileUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.SuggestSchoolsUseCase
import com.mpaitier.parcoeur.features.account.domain.usecases.validateUsername
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// schoolSuggestions are the known schools matching what is typed in the school field.
// usernameError explains why the last save refused the username.
data class ProfileUiState(
    val username: String = "",
    val school: String = "",
    val promo: String = "",
    val saved: Profile = Profile(),
    val schoolSuggestions: List<String> = emptyList(),
    val usernameError: UsernameError? = null,
    val isSaving: Boolean = false
) {
    val hasChanges: Boolean get() = Profile(username.trim(), school.trim(), promo.trim()) != saved

    // A username is always required, even when only the school changes
    val canSave: Boolean get() = hasChanges && username.isNotBlank() && !isSaving
}

class ProfileViewModel(
    getProfileUseCase: GetProfileUseCase,
    schoolRepository: SchoolRepository,
    private val suggestSchoolsUseCase: SuggestSchoolsUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val claimUsernameUseCase: ClaimUsernameUseCase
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
                        current.copy(
                            username = profile.username,
                            school = profile.school,
                            promo = profile.promo,
                            saved = profile
                        )
                    }
                }
            }
        }
    }

    fun onUsernameChange(username: String) = fields.update { it.copy(username = username, usernameError = null) }

    fun onSchoolChange(school: String) = fields.update { it.copy(school = school) }

    fun onPromoChange(promo: String) = fields.update { it.copy(promo = promo) }

    // The school and the promo are saved first: in the profile step, the
    // navigation leaves the screen as soon as the username is reserved
    fun save() {
        val current = fields.value
        if (current.isSaving) return
        val username = current.username.trim()
        validateUsername(username)?.let { error ->
            fields.update { it.copy(usernameError = error) }
            return
        }
        fields.update { it.copy(isSaving = true, usernameError = null) }
        viewModelScope.launch {
            val studiesChanged = current.school.trim() != current.saved.school ||
                current.promo.trim() != current.saved.promo
            if (studiesChanged) saveProfileUseCase(current.school, current.promo)
            val result = if (username != current.saved.username) {
                claimUsernameUseCase(username)
            } else {
                Result.success(Unit)
            }
            val error = result.exceptionOrNull()?.let { (it as? UsernameException)?.error ?: UsernameError.UNKNOWN }
            fields.update { it.copy(isSaving = false, usernameError = error) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.profileRepository
                ProfileViewModel(
                    getProfileUseCase = GetProfileUseCase(repository),
                    schoolRepository = AppContainer.schoolRepository,
                    suggestSchoolsUseCase = SuggestSchoolsUseCase(),
                    saveProfileUseCase = SaveProfileUseCase(repository, AppContainer.schoolRepository),
                    claimUsernameUseCase = ClaimUsernameUseCase(repository)
                )
            }
        }
    }
}
