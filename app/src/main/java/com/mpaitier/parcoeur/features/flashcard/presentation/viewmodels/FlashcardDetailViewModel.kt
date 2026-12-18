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
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.SetFlashcardVisibilityUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// flashcard is null once loaded if it does not exist. neighbors places it among
// the flashcards of its chapter, for the arrows.
data class FlashcardDetailUiState(
    val flashcard: Flashcard? = null,
    val neighbors: FlashcardNeighbors? = null,
    val isLoading: Boolean = true
)

// The arrows change the flashcard shown without leaving the screen, so the
// cards can slide like on a conveyor belt. The one shown is kept in the saved
// state.
class FlashcardDetailViewModel(
    private val savedStateHandle: SavedStateHandle,
    getFlashcardNeighborsUseCase: GetFlashcardNeighborsUseCase,
    private val deleteFlashcardUseCase: DeleteFlashcardUseCase,
    private val setFlashcardVisibilityUseCase: SetFlashcardVisibilityUseCase
) : ViewModel() {
    private val shownId: StateFlow<String> = savedStateHandle.getStateFlow(
        SHOWN_KEY,
        savedStateHandle.toRoute<Route.FlashcardDetail>().flashcardId
    )

    val uiState: StateFlow<FlashcardDetailUiState> = getFlashcardNeighborsUseCase(shownId)
        .map { place ->
            FlashcardDetailUiState(flashcard = place?.flashcard, neighbors = place?.neighbors, isLoading = false)
        }
        .stateInViewModel(viewModelScope, FlashcardDetailUiState())

    fun showFlashcard(flashcardId: String) {
        savedStateHandle[SHOWN_KEY] = flashcardId
    }

    fun setVisibility(isPublic: Boolean) {
        val id = shownId.value
        viewModelScope.launch { setFlashcardVisibilityUseCase(id, isPublic) }
    }

    // onDeleted is called once the flashcard is gone, to leave the screen
    fun deleteFlashcard(onDeleted: () -> Unit) {
        val id = shownId.value
        viewModelScope.launch {
            deleteFlashcardUseCase(id)
            onDeleted()
        }
    }

    companion object {
        private const val SHOWN_KEY = "shown_flashcard_id"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.flashcardRepository
                FlashcardDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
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
