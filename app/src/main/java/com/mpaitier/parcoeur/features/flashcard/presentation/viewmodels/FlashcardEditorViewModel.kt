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
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.UpdateFlashcardUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.GetSettingsUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

// original is the flashcard being edited, null for a new one
data class FlashcardEditorUiState(
    val isEditing: Boolean = false,
    val original: Flashcard? = null,
    val vibrationsEnabled: Boolean = true,
    val isLoading: Boolean = true
)

// Creation of a flashcard in its chapter, or edition of an existing one
class FlashcardEditorViewModel(
    savedStateHandle: SavedStateHandle,
    getFlashcardUseCase: GetFlashcardUseCase,
    getSettingsUseCase: GetSettingsUseCase,
    private val addFlashcardUseCase: AddFlashcardUseCase,
    private val updateFlashcardUseCase: UpdateFlashcardUseCase
) : ViewModel() {
    private val route = savedStateHandle.toRoute<Route.FlashcardEditor>()
    private val isEditing = route.flashcardId.isNotEmpty()

    val uiState: StateFlow<FlashcardEditorUiState> = combine(
        if (isEditing) getFlashcardUseCase(route.flashcardId) else flowOf(null),
        getSettingsUseCase()
    ) { flashcard, settings ->
        FlashcardEditorUiState(
            isEditing = isEditing,
            original = flashcard,
            vibrationsEnabled = settings.vibrationsEnabled,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, FlashcardEditorUiState(isEditing = isEditing))

    // onSaved is called once the flashcard is saved
    fun save(question: String, answer: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            if (isEditing) {
                updateFlashcardUseCase(route.flashcardId, question, answer)
            } else {
                addFlashcardUseCase(route.chapterId, question, answer)
            }
            onSaved()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.flashcardRepository
                FlashcardEditorViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getFlashcardUseCase = GetFlashcardUseCase(repository),
                    getSettingsUseCase = GetSettingsUseCase(AppContainer.settingsRepository),
                    addFlashcardUseCase = AddFlashcardUseCase(repository, AppContainer.chapterRepository),
                    updateFlashcardUseCase = UpdateFlashcardUseCase(repository)
                )
            }
        }
    }
}
