package com.mpaitier.parcoeur.features.learning.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChapterUseCase
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.usecases.BuildReviewSessionUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.ReviewDefinitionUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val isLoading: Boolean = true,
    val chapterTitle: String = "",
    val cards: List<Definition> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerVisible: Boolean = false,
    val knownCount: Int = 0,
    val forgottenCount: Int = 0
) {
    val currentCard: Definition? get() = cards.getOrNull(currentIndex)
    val isFinished: Boolean get() = !isLoading && cards.isNotEmpty() && currentIndex >= cards.size
}

// The cards are read once at the start: changing levels during the review
// must not reorder the remaining cards.
class ReviewViewModel(
    savedStateHandle: SavedStateHandle,
    private val getChapterUseCase: GetChapterUseCase,
    private val buildReviewSessionUseCase: BuildReviewSessionUseCase,
    private val reviewDefinitionUseCase: ReviewDefinitionUseCase
) : ViewModel() {
    private val chapterId = savedStateHandle.toRoute<Route.Review>().chapterId

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val chapterTitle = getChapterUseCase(chapterId).first()?.title.orEmpty()
            val cards = buildReviewSessionUseCase(chapterId)
            _uiState.value = ReviewUiState(isLoading = false, chapterTitle = chapterTitle, cards = cards)
        }
    }

    fun showAnswer() {
        _uiState.update { it.copy(isAnswerVisible = true) }
    }

    fun answer(known: Boolean) {
        val card = _uiState.value.currentCard ?: return
        viewModelScope.launch { reviewDefinitionUseCase(card, known) }
        _uiState.update { state ->
            state.copy(
                currentIndex = state.currentIndex + 1,
                isAnswerVisible = false,
                knownCount = if (known) state.knownCount + 1 else state.knownCount,
                forgottenCount = if (known) state.forgottenCount else state.forgottenCount + 1
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReviewViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getChapterUseCase = GetChapterUseCase(AppContainer.chapterRepository),
                    buildReviewSessionUseCase = BuildReviewSessionUseCase(AppContainer.definitionRepository),
                    reviewDefinitionUseCase = ReviewDefinitionUseCase(AppContainer.definitionRepository)
                )
            }
        }
    }
}
