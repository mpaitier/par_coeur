package com.mpaitier.parcoeur.features.definition.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.usecases.DeleteDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.GetDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.SetDefinitionVisibilityUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.UpdateDefinitionUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// definition is null once loaded if it does not exist
data class DefinitionDetailUiState(val definition: Definition? = null, val isLoading: Boolean = true)

class DefinitionDetailViewModel(
    savedStateHandle: SavedStateHandle,
    getDefinitionUseCase: GetDefinitionUseCase,
    private val updateDefinitionUseCase: UpdateDefinitionUseCase,
    private val deleteDefinitionUseCase: DeleteDefinitionUseCase,
    private val setDefinitionVisibilityUseCase: SetDefinitionVisibilityUseCase
) : ViewModel() {
    private val definitionId = savedStateHandle.toRoute<Route.DefinitionDetail>().definitionId

    val uiState: StateFlow<DefinitionDetailUiState> = getDefinitionUseCase(definitionId)
        .map { definition -> DefinitionDetailUiState(definition = definition, isLoading = false) }
        .stateInViewModel(viewModelScope, DefinitionDetailUiState())

    fun updateDefinition(term: String, content: String) {
        viewModelScope.launch { updateDefinitionUseCase(definitionId, term, content) }
    }

    fun setVisibility(isPublic: Boolean) {
        viewModelScope.launch { setDefinitionVisibilityUseCase(definitionId, isPublic) }
    }

    // onDeleted is called once the definition is gone, to leave the screen
    fun deleteDefinition(onDeleted: () -> Unit) {
        viewModelScope.launch {
            deleteDefinitionUseCase(definitionId)
            onDeleted()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.definitionRepository
                DefinitionDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getDefinitionUseCase = GetDefinitionUseCase(repository),
                    updateDefinitionUseCase = UpdateDefinitionUseCase(repository),
                    deleteDefinitionUseCase = DeleteDefinitionUseCase(repository),
                    setDefinitionVisibilityUseCase = SetDefinitionVisibilityUseCase(
                        repository,
                        AppContainer.chapterRepository
                    )
                )
            }
        }
    }
}
