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
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.launch

// Creation of a definition in its chapter, on its own screen
class DefinitionCreationViewModel(
    savedStateHandle: SavedStateHandle,
    private val addDefinitionUseCase: AddDefinitionUseCase
) : ViewModel() {
    private val chapterId = savedStateHandle.toRoute<Route.DefinitionCreation>().chapterId

    fun createDefinition(term: String, content: String, onCreated: () -> Unit) {
        viewModelScope.launch {
            addDefinitionUseCase(chapterId, term, content)
            onCreated()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DefinitionCreationViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    addDefinitionUseCase = AddDefinitionUseCase(
                        AppContainer.definitionRepository,
                        AppContainer.chapterRepository
                    )
                )
            }
        }
    }
}
