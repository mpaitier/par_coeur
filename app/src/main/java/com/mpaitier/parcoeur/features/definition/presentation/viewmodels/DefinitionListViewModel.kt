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
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChapterUseCase
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.usecases.GetDefinitionsUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

data class DefinitionListUiState(
    val chapterTitle: String = "",
    val definitions: List<Definition> = emptyList(),
    val isLoading: Boolean = true
)

class DefinitionListViewModel(
    savedStateHandle: SavedStateHandle,
    getChapterUseCase: GetChapterUseCase,
    getDefinitionsUseCase: GetDefinitionsUseCase
) : ViewModel() {
    private val chapterId = savedStateHandle.toRoute<Route.DefinitionList>().chapterId

    val uiState: StateFlow<DefinitionListUiState> = combine(
        getChapterUseCase(chapterId),
        getDefinitionsUseCase(chapterId)
    ) { chapter, definitions ->
        DefinitionListUiState(chapterTitle = chapter?.title.orEmpty(), definitions = definitions, isLoading = false)
    }.stateInViewModel(viewModelScope, DefinitionListUiState())

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DefinitionListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getChapterUseCase = GetChapterUseCase(AppContainer.chapterRepository),
                    getDefinitionsUseCase = GetDefinitionsUseCase(AppContainer.definitionRepository)
                )
            }
        }
    }
}
