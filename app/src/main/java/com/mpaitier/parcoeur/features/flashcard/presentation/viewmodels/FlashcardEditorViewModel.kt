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
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveUploadedImageCountUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.PrepareImagesUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.ReleaseImagesUseCase
import com.mpaitier.parcoeur.features.settings.domain.usecases.GetSettingsUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

// original is the flashcard being edited, null for a new one. uploadedImageCount
// is the number of images the user sent from their device, for the editor.
data class FlashcardEditorUiState(
    val isEditing: Boolean = false,
    val original: Flashcard? = null,
    val vibrationsEnabled: Boolean = true,
    val uploadedImageCount: Int = 0,
    val isLoading: Boolean = true
)

// What the editor saves, already trimmed: hint and answerTemplate are empty when not written
data class FlashcardTexts(val question: String, val answer: String, val hint: String, val answerTemplate: String)

// Creation of a flashcard in its chapter, or edition of an existing one
class FlashcardEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val getFlashcardUseCase: GetFlashcardUseCase,
    getSettingsUseCase: GetSettingsUseCase,
    observeUploadedImageCountUseCase: ObserveUploadedImageCountUseCase,
    private val addFlashcardUseCase: AddFlashcardUseCase,
    private val updateFlashcardUseCase: UpdateFlashcardUseCase,
    private val prepareImagesUseCase: PrepareImagesUseCase,
    private val releaseImagesUseCase: ReleaseImagesUseCase
) : ViewModel() {
    private val route = savedStateHandle.toRoute<Route.FlashcardEditor>()
    private val isEditing = route.flashcardId.isNotEmpty()

    val uiState: StateFlow<FlashcardEditorUiState> = combine(
        if (isEditing) getFlashcardUseCase(route.flashcardId) else flowOf(null),
        getSettingsUseCase(),
        observeUploadedImageCountUseCase()
    ) { flashcard, settings, uploadedImageCount ->
        FlashcardEditorUiState(
            isEditing = isEditing,
            original = flashcard,
            vibrationsEnabled = settings.vibrationsEnabled,
            uploadedImageCount = uploadedImageCount,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, FlashcardEditorUiState(isEditing = isEditing))

    // Sends the new images of the question, saves the flashcard, then deletes the
    // files of the removed images. onDone gets null once it is saved, or what went
    // wrong with the images (nothing is saved then).
    fun save(texts: FlashcardTexts, images: List<ImageInput>, onDone: (ImageError?) -> Unit) {
        viewModelScope.launch {
            val before = if (isEditing) {
                getFlashcardUseCase(route.flashcardId).first()?.images.orEmpty()
            } else {
                emptyList()
            }
            val prepared = prepareImagesUseCase(original = before, inputs = images).getOrElse { error ->
                onDone((error as? ImageException)?.error ?: ImageError.NETWORK)
                return@launch
            }
            if (isEditing) {
                updateFlashcardUseCase(
                    id = route.flashcardId,
                    question = texts.question,
                    answer = texts.answer,
                    images = prepared,
                    hint = texts.hint,
                    answerTemplate = texts.answerTemplate
                )
            } else {
                addFlashcardUseCase(
                    chapterId = route.chapterId,
                    question = texts.question,
                    answer = texts.answer,
                    images = prepared,
                    hint = texts.hint,
                    answerTemplate = texts.answerTemplate
                )
            }
            onDone(null)
            releaseImagesUseCase(before = before, after = prepared)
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
                    observeUploadedImageCountUseCase = AppContainer.observeUploadedImageCountUseCase(),
                    addFlashcardUseCase = AddFlashcardUseCase(repository, AppContainer.chapterRepository),
                    updateFlashcardUseCase = UpdateFlashcardUseCase(repository),
                    prepareImagesUseCase = AppContainer.prepareImagesUseCase(),
                    releaseImagesUseCase = AppContainer.releaseImagesUseCase()
                )
            }
        }
    }
}
