package com.mpaitier.parcoeur.features.changelog.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.BuildConfig
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.changelog.domain.entities.ChangelogRelease
import com.mpaitier.parcoeur.features.changelog.domain.usecases.GetChangelogUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// releases is null while the changelog is read; failed when it cannot be.
// installedVersion is the version of the app running, to mark it in the list.
data class ChangelogUiState(
    val releases: List<ChangelogRelease>? = null,
    val failed: Boolean = false,
    val installedVersion: String = ""
)

class ChangelogViewModel(getChangelogUseCase: GetChangelogUseCase, installedVersion: String) : ViewModel() {
    private val _state = MutableStateFlow(ChangelogUiState(installedVersion = installedVersion))
    val state: StateFlow<ChangelogUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val releases = getChangelogUseCase()
            _state.value = _state.value.copy(releases = releases.orEmpty(), failed = releases == null)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ChangelogViewModel(
                    // The next version only shows in the test builds
                    getChangelogUseCase = GetChangelogUseCase(AppContainer.changelogRepository, BuildConfig.DEBUG),
                    installedVersion = BuildConfig.VERSION_NAME
                )
            }
        }
    }
}
