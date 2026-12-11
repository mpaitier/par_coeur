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
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveUploadedImageCountUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.PrepareImagesUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Creation of a definition in its chapter, on its own screen
class DefinitionCreationViewModel(
    savedStateHandle: SavedStateHandle,
    observeUploadedImageCountUseCase: ObserveUploadedImageCountUseCase,
    private val addDefinitionUseCase: AddDefinitionUseCase,
    private val prepareImagesUseCase: PrepareImagesUseCase
) : ViewModel() {
    private val chapterId = savedStateHandle.toRoute<Route.DefinitionCreation>().chapterId

    // Images the user already sent from their device, for the limit shown in the editor
    val uploadedImageCount: StateFlow<Int> = observeUploadedImageCountUseCase().stateInViewModel(viewModelScope, 0)

    // Sends the picked images, then saves the definition. onDone gets null once
    // it is saved, or what went wrong with the images (nothing is saved then).
    fun createDefinition(term: String, content: String, images: List<ImageInput>, onDone: (ImageError?) -> Unit) {
        viewModelScope.launch {
            val prepared = prepareImagesUseCase(original = emptyList(), inputs = images).getOrElse { error ->
                onDone((error as? ImageException)?.error ?: ImageError.NETWORK)
                return@launch
            }
            addDefinitionUseCase(chapterId, term, content, images = prepared)
            onDone(null)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DefinitionCreationViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    observeUploadedImageCountUseCase = AppContainer.observeUploadedImageCountUseCase(),
                    addDefinitionUseCase = AddDefinitionUseCase(
                        AppContainer.definitionRepository,
                        AppContainer.chapterRepository
                    ),
                    prepareImagesUseCase = AppContainer.prepareImagesUseCase()
                )
            }
        }
    }
}
