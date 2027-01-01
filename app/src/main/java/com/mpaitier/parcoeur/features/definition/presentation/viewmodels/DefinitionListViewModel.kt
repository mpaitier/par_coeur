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
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardSortUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardsUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.PickFlashcardsUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.SelectFlashcardSortUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.SortFlashcardsUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseSeries
import com.mpaitier.parcoeur.features.learning.domain.usecases.PickExerciseDefinitionsUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.ResetLearningUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DefinitionListUiState(
    val chapterTitle: String = "",
    val definitions: List<Definition> = emptyList(),
    // In the order chosen with flashcardSort
    val flashcards: List<Flashcard> = emptyList(),
    val flashcardSort: FlashcardSort = FlashcardSort(),
    val isLoading: Boolean = true
)

class DefinitionListViewModel(
    savedStateHandle: SavedStateHandle,
    getChapterUseCase: GetChapterUseCase,
    getDefinitionsUseCase: GetDefinitionsUseCase,
    getFlashcardsUseCase: GetFlashcardsUseCase,
    getFlashcardSortUseCase: GetFlashcardSortUseCase,
    private val sortFlashcardsUseCase: SortFlashcardsUseCase,
    private val selectFlashcardSortUseCase: SelectFlashcardSortUseCase,
    private val pickExerciseDefinitionsUseCase: PickExerciseDefinitionsUseCase,
    private val pickFlashcardsUseCase: PickFlashcardsUseCase,
    private val resetLearningUseCase: ResetLearningUseCase
) : ViewModel() {
    // Read by the screen for the export of the chapter
    val chapterId = savedStateHandle.toRoute<Route.DefinitionList>().chapterId

    val uiState: StateFlow<DefinitionListUiState> = combine(
        getChapterUseCase(chapterId),
        getDefinitionsUseCase(chapterId),
        getFlashcardsUseCase(chapterId),
        getFlashcardSortUseCase()
    ) { chapter, definitions, flashcards, flashcardSort ->
        DefinitionListUiState(
            chapterTitle = chapter?.title.orEmpty(),
            definitions = definitions,
            flashcards = sortFlashcardsUseCase(flashcards, flashcardSort),
            flashcardSort = flashcardSort,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, DefinitionListUiState())

    // The order already used is flipped, another one starts in its default direction
    fun selectFlashcardSort(order: FlashcardSortOrder) {
        viewModelScope.launch { selectFlashcardSortUseCase(order) }
    }

    // Every definition of the chapter back to the first level; the flashcards do not change
    fun resetDefinitions() {
        viewModelScope.launch { resetLearningUseCase.chapter(chapterId) }
    }

    // The games dialog is opened from the screen, which collects the state
    fun countDefinitions(filter: ExerciseFilter): Int =
        pickExerciseDefinitionsUseCase.count(uiState.value.definitions, filter)

    // Ids of the definitions to practice, in order: one at random or all of them in the chosen order
    fun pickDefinitions(filter: ExerciseFilter, series: ExerciseSeries): List<String> =
        pickExerciseDefinitionsUseCase.pick(uiState.value.definitions, filter, series)

    fun countFlashcards(filter: FlashcardFilter): Int = pickFlashcardsUseCase.count(uiState.value.flashcards, filter)

    // Ids of the flashcards to answer, in order: one at random or all of them in the chosen order
    fun pickFlashcards(filter: FlashcardFilter, series: ExerciseSeries): List<String> =
        pickFlashcardsUseCase.pick(uiState.value.flashcards, filter, series)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DefinitionListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getChapterUseCase = GetChapterUseCase(AppContainer.chapterRepository),
                    getDefinitionsUseCase = GetDefinitionsUseCase(AppContainer.definitionRepository),
                    getFlashcardsUseCase = GetFlashcardsUseCase(AppContainer.flashcardRepository),
                    getFlashcardSortUseCase = GetFlashcardSortUseCase(AppContainer.flashcardSortRepository),
                    sortFlashcardsUseCase = SortFlashcardsUseCase(),
                    selectFlashcardSortUseCase = SelectFlashcardSortUseCase(AppContainer.flashcardSortRepository),
                    pickExerciseDefinitionsUseCase = PickExerciseDefinitionsUseCase(),
                    pickFlashcardsUseCase = PickFlashcardsUseCase(),
                    resetLearningUseCase = ResetLearningUseCase(AppContainer.definitionRepository)
                )
            }
        }
    }
}
