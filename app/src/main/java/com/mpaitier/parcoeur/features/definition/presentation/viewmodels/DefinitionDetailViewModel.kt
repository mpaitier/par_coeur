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
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveUploadedImageCountUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.PrepareImagesUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.ReleaseImagesUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// definition is null once loaded if it does not exist. uploadedImageCount is
// the number of images the user sent from their device, for the editor.
data class DefinitionDetailUiState(
    val definition: Definition? = null,
    val uploadedImageCount: Int = 0,
    val isLoading: Boolean = true
)

class DefinitionDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getDefinitionUseCase: GetDefinitionUseCase,
    observeUploadedImageCountUseCase: ObserveUploadedImageCountUseCase,
    private val updateDefinitionUseCase: UpdateDefinitionUseCase,
    private val prepareImagesUseCase: PrepareImagesUseCase,
    private val releaseImagesUseCase: ReleaseImagesUseCase,
    private val deleteDefinitionUseCase: DeleteDefinitionUseCase,
    private val setDefinitionVisibilityUseCase: SetDefinitionVisibilityUseCase
) : ViewModel() {
    private val definitionId = savedStateHandle.toRoute<Route.DefinitionDetail>().definitionId

    val uiState: StateFlow<DefinitionDetailUiState> = combine(
        getDefinitionUseCase(definitionId),
        observeUploadedImageCountUseCase()
    ) { definition, uploadedImageCount ->
        DefinitionDetailUiState(definition = definition, uploadedImageCount = uploadedImageCount, isLoading = false)
    }.stateInViewModel(viewModelScope, DefinitionDetailUiState())

    // Sends the new images, saves the definition, then deletes the files of the
    // removed images. onDone gets null once it is saved, or what went wrong with
    // the images (nothing is saved then).
    fun updateDefinition(term: String, content: String, images: List<ImageInput>, onDone: (ImageError?) -> Unit) {
        viewModelScope.launch {
            val before = getDefinitionUseCase(definitionId).first()?.images.orEmpty()
            val prepared = prepareImagesUseCase(original = before, inputs = images).getOrElse { error ->
                onDone((error as? ImageException)?.error ?: ImageError.NETWORK)
                return@launch
            }
            updateDefinitionUseCase(definitionId, term, content, prepared)
            onDone(null)
            releaseImagesUseCase(before = before, after = prepared)
        }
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
                    observeUploadedImageCountUseCase = AppContainer.observeUploadedImageCountUseCase(),
                    updateDefinitionUseCase = UpdateDefinitionUseCase(repository),
                    prepareImagesUseCase = AppContainer.prepareImagesUseCase(),
                    releaseImagesUseCase = AppContainer.releaseImagesUseCase(),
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
