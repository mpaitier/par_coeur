package com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels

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
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardNeighbors
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.DeleteFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardNeighborsUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.SetFlashcardVisibilityUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// flashcard is null once loaded if it does not exist. neighbors places it among
// the flashcards of its chapter, for the arrows.
data class FlashcardDetailUiState(
    val flashcard: Flashcard? = null,
    val neighbors: FlashcardNeighbors? = null,
    val isLoading: Boolean = true
)

class FlashcardDetailViewModel(
    savedStateHandle: SavedStateHandle,
    getFlashcardUseCase: GetFlashcardUseCase,
    getFlashcardNeighborsUseCase: GetFlashcardNeighborsUseCase,
    private val deleteFlashcardUseCase: DeleteFlashcardUseCase,
    private val setFlashcardVisibilityUseCase: SetFlashcardVisibilityUseCase
) : ViewModel() {
    private val flashcardId = savedStateHandle.toRoute<Route.FlashcardDetail>().flashcardId

    val uiState: StateFlow<FlashcardDetailUiState> = combine(
        getFlashcardUseCase(flashcardId),
        getFlashcardNeighborsUseCase(flashcardId)
    ) { flashcard, neighbors ->
        FlashcardDetailUiState(flashcard = flashcard, neighbors = neighbors, isLoading = false)
    }.stateInViewModel(viewModelScope, FlashcardDetailUiState())

    fun setVisibility(isPublic: Boolean) {
        viewModelScope.launch { setFlashcardVisibilityUseCase(flashcardId, isPublic) }
    }

    // onDeleted is called once the flashcard is gone, to leave the screen
    fun deleteFlashcard(onDeleted: () -> Unit) {
        viewModelScope.launch {
            deleteFlashcardUseCase(flashcardId)
            onDeleted()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.flashcardRepository
                FlashcardDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getFlashcardUseCase = GetFlashcardUseCase(repository),
                    getFlashcardNeighborsUseCase = GetFlashcardNeighborsUseCase(
                        repository,
                        AppContainer.flashcardSortRepository
                    ),
                    deleteFlashcardUseCase = DeleteFlashcardUseCase(repository),
                    setFlashcardVisibilityUseCase = SetFlashcardVisibilityUseCase(
                        repository,
                        AppContainer.chapterRepository
                    )
                )
            }
        }
    }
}
