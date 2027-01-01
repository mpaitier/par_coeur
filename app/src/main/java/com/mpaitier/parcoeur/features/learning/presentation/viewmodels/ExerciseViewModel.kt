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
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.usecases.GetDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.UpdateDefinitionUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.BlankPageResult
import com.mpaitier.parcoeur.features.learning.domain.entities.Exercise
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.usecases.BuildExerciseUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.CheckExerciseUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.IsChapterLearnedUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.ReviewDefinitionUseCase
import com.mpaitier.parcoeur.features.network.domain.usecases.ObserveNetworkUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// answers holds what the user typed in each blank (for FIRST_LETTER, the letters after
// the given one). placedChoices maps a blank to the index of the word placed in it
// (PLACE_WORDS). correctBlanks or blankPageResult are set once the exercise is checked,
// givenAnswers then keeps the complete word given in each blank.
// A blank page with differences waits for the user's own verdict (blankPageAccepted).
// Typed blanks with wrong answers wait too: the user counts the answer as right
// or wrong (blanksAccepted), or tries again.
data class ExerciseUiState(
    val exercise: Exercise? = null,
    val answers: Map<Int, String> = emptyMap(),
    val placedChoices: Map<Int, Int> = emptyMap(),
    val selectedBlank: Int? = null,
    val blankPageText: String = "",
    val correctBlanks: Set<Int>? = null,
    val givenAnswers: Map<Int, String> = emptyMap(),
    val blanksAccepted: Boolean? = null,
    val blankPageResult: BlankPageResult? = null,
    val blankPageAccepted: Boolean? = null,
    val attempt: Int = 0,
    // Place of the definition in a series of exercises (1 of 1 for a single one)
    val position: Int = 1,
    val total: Int = 1,
    // Results of the series so far, in its order, and whether they are shown
    val outcomes: List<ExerciseOutcome> = emptyList(),
    val showRecap: Boolean = false,
    val isLoading: Boolean = true
) {
    val hasNext: Boolean get() = position < total

    // The recap is offered once the last definition of a series is done
    val canShowRecap: Boolean get() = total > 1 && !hasNext && isDecided

    val isChecked: Boolean get() = correctBlanks != null || blankPageResult != null

    // Checked blanks that do not match the expected word
    val wrongBlanks: Set<Int>
        get() = correctBlanks?.let { correct ->
            exercise?.blanks.orEmpty().map { it.index }.filter { it !in correct }.toSet()
        } ?: emptySet()

    // Typed answers can hold a typo: the user decides whether the wrong ones count.
    // Placed words (level 1) are always spelled right, so they are never judged.
    val awaitsBlanksVerdict: Boolean
        get() = correctBlanks != null &&
            exercise?.kind != ExerciseKind.PLACE_WORDS &&
            wrongBlanks.isNotEmpty() &&
            blanksAccepted == null

    val isPassed: Boolean
        get() = if (blankPageResult != null) {
            blankPageResult.isExact || blankPageAccepted == true
        } else {
            correctBlanks != null && (correctBlanks.size == exercise?.blanks?.size || blanksAccepted == true)
        }

    // The result is known once the user has given a verdict on what the correction could not decide
    val isDecided: Boolean
        get() = when {
            blankPageResult != null -> blankPageResult.isExact || blankPageAccepted != null
            correctBlanks != null -> !awaitsBlanksVerdict
            else -> false
        }

    val canCheck: Boolean
        get() = when (exercise?.kind) {
            null -> false
            ExerciseKind.BLANK_PAGE -> blankPageText.isNotBlank()
            ExerciseKind.PLACE_WORDS -> exercise.blanks.all { it.index in placedChoices }
            else -> exercise.blanks.all { answers[it.index].orEmpty().isNotBlank() }
        }
}

// What happened to one definition of a series: the last attempt counts.
// level is the level after the exercise.
data class ExerciseOutcome(val position: Int, val term: String, val passed: Boolean, val level: LearningLevel)

class ExerciseViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val getDefinitionUseCase: GetDefinitionUseCase,
    private val buildExerciseUseCase: BuildExerciseUseCase,
    private val checkExerciseUseCase: CheckExerciseUseCase,
    private val reviewDefinitionUseCase: ReviewDefinitionUseCase,
    private val updateDefinitionUseCase: UpdateDefinitionUseCase,
    private val isChapterLearnedUseCase: IsChapterLearnedUseCase,
    observeNetworkUseCase: ObserveNetworkUseCase
) : ViewModel() {
    // Offline, the recap says the results wait to be sent
    val isOnline: StateFlow<Boolean> = observeNetworkUseCase()

    private val route = savedStateHandle.toRoute<Route.Exercise>()
    private val definitionIds = listOf(route.definitionId) + route.queuedIds

    // Kept in the saved state: a series goes on from the same definition after the app is killed
    private var index: Int
        get() = savedStateHandle[INDEX_KEY] ?: 0
        set(value) {
            savedStateHandle[INDEX_KEY] = value
        }
    private var definition: Definition? = null

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    // The review just saved completed the chapter: confetti, until they are gone
    private val _showConfetti = MutableStateFlow(false)
    val showConfetti: StateFlow<Boolean> = _showConfetti.asStateFlow()

    init {
        start()
    }

    // Reads the definition and builds a new exercise (also used by "try again")
    fun start() {
        viewModelScope.launch {
            val current = getDefinitionUseCase(definitionIds[index]).first()
            definition = current
            _uiState.value = ExerciseUiState(
                exercise = current?.let { buildExerciseUseCase(it) },
                attempt = _uiState.value.attempt + 1,
                position = index + 1,
                total = definitionIds.size,
                outcomes = _uiState.value.outcomes,
                isLoading = false
            )
        }
    }

    // Next definition of the series
    fun next() {
        if (index >= definitionIds.lastIndex) return
        index += 1
        start()
    }

    fun showRecap() {
        _uiState.update { if (it.canShowRecap) it.copy(showRecap = true) else it }
    }

    fun selectBlank(index: Int) {
        _uiState.update { state ->
            if (state.isChecked) return@update state
            // Tapping a filled blank sends its word back to the list
            state.copy(selectedBlank = index, placedChoices = state.placedChoices - index)
        }
    }

    // The word goes to the selected blank, or to the first empty one
    fun placeChoice(choiceIndex: Int) {
        _uiState.update { state ->
            val exercise = state.exercise ?: return@update state
            if (state.isChecked || choiceIndex in state.placedChoices.values) return@update state
            val target = state.selectedBlank ?: exercise.blanks.firstOrNull { it.index !in state.placedChoices }?.index
            if (target == null) return@update state
            state.copy(placedChoices = state.placedChoices + (target to choiceIndex), selectedBlank = null)
        }
    }

    fun setAnswer(index: Int, text: String) {
        _uiState.update { if (it.isChecked) it else it.copy(answers = it.answers + (index to text)) }
    }

    fun setBlankPageText(text: String) {
        _uiState.update { if (it.isChecked) it else it.copy(blankPageText = text) }
    }

    // Corrects the exercise and records the result: the level goes up if it is passed
    fun check() {
        val state = _uiState.value
        val exercise = state.exercise ?: return
        val reviewed = definition ?: return
        if (state.isChecked || !state.canCheck) return

        val checked = if (exercise.kind == ExerciseKind.BLANK_PAGE) {
            state.copy(blankPageResult = checkExerciseUseCase.checkBlankPage(exercise.content, state.blankPageText))
        } else {
            val given = fullAnswers(state, exercise)
            state.copy(correctBlanks = checkExerciseUseCase.correctBlanks(exercise, given), givenAnswers = given)
        }
        _uiState.value = checked
        if (checked.isDecided) record(reviewed, passed = checked.isPassed)
    }

    // The user counts the answers as right (only typos) or wrong, and the result is recorded.
    // Trying again instead (start) records nothing.
    fun judgeBlanks(accepted: Boolean) {
        val state = _uiState.value
        val reviewed = definition ?: return
        if (!state.awaitsBlanksVerdict) return
        val judged = state.copy(blanksAccepted = accepted)
        _uiState.value = judged
        record(reviewed, passed = judged.isPassed)
    }

    // The user decides whether the differences of the blank page invalidate it
    fun judgeBlankPage(accepted: Boolean) {
        val state = _uiState.value
        val reviewed = definition ?: return
        if (state.blankPageResult == null || state.isDecided) return
        val judged = state.copy(blankPageAccepted = accepted)
        _uiState.value = judged
        record(reviewed, passed = judged.isPassed)
    }

    // Fixes the definition from its correction, then goes back to it. A blank
    // page still waiting for the verdict of the user is compared again with the
    // fixed text: fixing a typo can make the copy exact. The blanks of levels
    // 1 to 3 come from the old text; the next exercise uses the new one.
    fun editDefinition(term: String, content: String) {
        val current = definition ?: return
        if (!_uiState.value.isChecked) return
        viewModelScope.launch {
            updateDefinitionUseCase(current.id, term, content)
            val updated = getDefinitionUseCase(current.id).first() ?: return@launch
            definition = updated
            val before = _uiState.value
            val exercise = before.exercise ?: return@launch
            val result = before.blankPageResult?.let {
                if (before.isDecided) it else checkExerciseUseCase.checkBlankPage(updated.content, before.blankPageText)
            }
            val after = before.copy(
                exercise = exercise.copy(term = updated.term, content = updated.content),
                blankPageResult = result
            )
            _uiState.value = after
            if (!before.isDecided && after.isDecided) record(updated, passed = after.isPassed)
        }
    }

    // Saves the result, then keeps it for the recap in place of an earlier attempt
    private fun record(reviewed: Definition, passed: Boolean) {
        val position = index + 1
        viewModelScope.launch {
            val level = reviewDefinitionUseCase(reviewed, known = passed)
            val outcome = ExerciseOutcome(position = position, term = reviewed.term, passed = passed, level = level)
            _uiState.update { state ->
                val others = state.outcomes.filter { it.position != position }
                state.copy(outcomes = (others + outcome).sortedBy { it.position })
            }
            // Only the review that makes the difference: training a learned definition does not count
            if (!reviewed.level.isLearned && level.isLearned && isChapterLearnedUseCase(reviewed.chapterId)) {
                _showConfetti.value = true
            }
        }
    }

    // Complete words given by the user, whatever the kind of exercise
    private fun fullAnswers(state: ExerciseUiState, exercise: Exercise): Map<Int, String> = when (exercise.kind) {
        ExerciseKind.PLACE_WORDS -> state.placedChoices.mapValues { (_, choice) -> exercise.choices[choice] }

        ExerciseKind.FIRST_LETTER -> exercise.blanks.associate { blank ->
            blank.index to blank.answer.take(1) + state.answers[blank.index].orEmpty()
        }

        else -> state.answers
    }

    fun endConfetti() {
        _showConfetti.value = false
    }

    companion object {
        private const val INDEX_KEY = "series_index"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ExerciseViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getDefinitionUseCase = GetDefinitionUseCase(AppContainer.definitionRepository),
                    buildExerciseUseCase = BuildExerciseUseCase(),
                    checkExerciseUseCase = CheckExerciseUseCase(),
                    reviewDefinitionUseCase = ReviewDefinitionUseCase(AppContainer.definitionRepository),
                    updateDefinitionUseCase = UpdateDefinitionUseCase(AppContainer.definitionRepository),
                    isChapterLearnedUseCase = IsChapterLearnedUseCase(
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    observeNetworkUseCase = AppContainer.observeNetworkUseCase()
                )
            }
        }
    }
}
