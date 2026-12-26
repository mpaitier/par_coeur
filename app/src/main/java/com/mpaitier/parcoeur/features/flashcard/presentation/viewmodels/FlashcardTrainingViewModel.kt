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
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.CheckFlashcardAnswerUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.ReviewFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.UpdateFlashcardUseCase
import com.mpaitier.parcoeur.features.network.domain.usecases.ObserveNetworkUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// isChecked: the answer was validated, the card shows the expected answer.
// isExact: the answer is exactly the expected text, right without asking.
// leaving is the result given to the card, while it leaves the screen.
// cardKey changes with each new card, which then comes down from the top.
// hintShown: the user looked at the hint, a right answer then counts as HINT.
// questionShown: the question is shown again during the correction.
// templateAdded: the answer template was added to the answer, once per card.
data class FlashcardTrainingUiState(
    val flashcard: Flashcard? = null,
    val answer: String = "",
    val isChecked: Boolean = false,
    val isExact: Boolean = false,
    val questionShown: Boolean = false,
    val hintShown: Boolean = false,
    val templateAdded: Boolean = false,
    val leaving: FlashcardResult? = null,
    val cardKey: Int = 0,
    val position: Int = 1,
    val total: Int = 1,
    // Results of the round so far, in its order, and whether the recap is shown
    val outcomes: List<FlashcardOutcome> = emptyList(),
    val showRecap: Boolean = false,
    val isLoading: Boolean = true
) {
    val canValidate: Boolean get() = flashcard != null && !isChecked

    // During the correction, until the card is judged
    val canTurn: Boolean get() = isChecked && leaving == null

    // Side of the card: the answer once checked, unless the question is shown again
    val showsAnswer: Boolean get() = isChecked && !questionShown

    // What a right answer is worth on this card: right, or right with the hint
    val rightResult: FlashcardResult get() = if (hintShown) FlashcardResult.HINT else FlashcardResult.RIGHT

    val canShowHint: Boolean get() = flashcard?.hint?.isNotBlank() == true && !isChecked && !hintShown

    val canAddTemplate: Boolean get() = flashcard?.answerTemplate?.isNotBlank() == true && !isChecked && !templateAdded
}

data class FlashcardOutcome(val flashcardId: String, val question: String, val result: FlashcardResult) {
    val missed: Boolean get() = result == FlashcardResult.WRONG
}

class FlashcardTrainingViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val getFlashcardUseCase: GetFlashcardUseCase,
    private val checkFlashcardAnswerUseCase: CheckFlashcardAnswerUseCase,
    private val reviewFlashcardUseCase: ReviewFlashcardUseCase,
    private val updateFlashcardUseCase: UpdateFlashcardUseCase,
    observeNetworkUseCase: ObserveNetworkUseCase
) : ViewModel() {
    // Offline, the recap says the results wait to be sent
    val isOnline: StateFlow<Boolean> = observeNetworkUseCase()

    // Kept in the saved state: the round goes on from the same card after the
    // app is killed. "Refaire les ratées" replaces the cards of the round.
    private var flashcardIds: List<String>
        get() = savedStateHandle.get<ArrayList<String>>(IDS_KEY)
            ?: savedStateHandle.toRoute<Route.FlashcardTraining>().flashcardIds
        set(value) {
            savedStateHandle[IDS_KEY] = ArrayList(value)
        }
    private var index: Int
        get() = savedStateHandle[INDEX_KEY] ?: 0
        set(value) {
            savedStateHandle[INDEX_KEY] = value
        }

    private val _uiState = MutableStateFlow(FlashcardTrainingUiState())
    val uiState: StateFlow<FlashcardTrainingUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val ids = flashcardIds
        viewModelScope.launch {
            val flashcard = getFlashcardUseCase(ids[index]).first()
            _uiState.update {
                FlashcardTrainingUiState(
                    flashcard = flashcard,
                    cardKey = it.cardKey + 1,
                    position = index + 1,
                    total = ids.size,
                    outcomes = it.outcomes,
                    isLoading = false
                )
            }
        }
    }

    fun setAnswer(text: String) {
        _uiState.update { if (it.isChecked) it else it.copy(answer = text) }
    }

    // Shows the hint before the answer is validated; it stays shown for the card
    fun showHint() {
        _uiState.update { if (it.canShowHint) it.copy(hintShown = true) else it }
    }

    // Adds the answer template at the end of the answer, keeping what was written.
    // It cannot be taken back.
    fun addTemplate() {
        _uiState.update { state ->
            val template = state.flashcard?.answerTemplate
            if (!state.canAddTemplate || template == null) {
                state
            } else {
                state.copy(answer = withTemplate(state.answer, template), templateAdded = true)
            }
        }
    }

    // Turns the card over: the answer can no longer change
    fun validate() {
        val state = _uiState.value
        val flashcard = state.flashcard ?: return
        if (!state.canValidate) return
        _uiState.value = state.copy(
            isChecked = true,
            isExact = checkFlashcardAnswerUseCase(expected = flashcard.answer, given = state.answer)
        )
    }

    // Shows the question again during the correction, then the answer
    fun turnCard() {
        _uiState.update { it.turned() }
    }

    // Fixes the flashcard from its correction, then goes back to it. The answer
    // of the user is compared again: fixing the expected answer can make it exact.
    fun editFlashcard(question: String, answer: String) {
        val state = _uiState.value
        val flashcard = state.flashcard ?: return
        if (!state.isChecked || state.leaving != null) return
        viewModelScope.launch {
            updateFlashcardUseCase(flashcard.id, question, answer)
            val updated = getFlashcardUseCase(flashcard.id).first() ?: return@launch
            _uiState.update {
                if (it.flashcard?.id != updated.id || it.leaving != null) {
                    it
                } else {
                    it.copy(
                        flashcard = updated,
                        isExact = checkFlashcardAnswerUseCase(expected = updated.answer, given = it.answer)
                    )
                }
            }
        }
    }

    // Saves the result right away, then lets the card leave the screen. A right
    // answer found with the hint is saved as HINT.
    fun judge(result: FlashcardResult) {
        val state = _uiState.value
        val flashcard = state.flashcard ?: return
        if (!state.isChecked || state.leaving != null) return
        val saved = if (result == FlashcardResult.RIGHT) state.rightResult else result
        viewModelScope.launch { reviewFlashcardUseCase(flashcard.id, saved) }
        val outcome = FlashcardOutcome(flashcard.id, flashcard.question, saved)
        _uiState.value = state.copy(leaving = saved, outcomes = state.outcomes + outcome)
    }

    // Called once the card has left: the next one, or the recap at the end
    fun next() {
        if (_uiState.value.leaving == null) return
        if (index < flashcardIds.lastIndex) {
            index += 1
            load()
        } else {
            _uiState.update { it.copy(showRecap = true) }
        }
    }

    // A new round with the missed cards only, in a new random order
    fun retryMissed() {
        val missed = _uiState.value.outcomes.filter { it.missed }.map { it.flashcardId }.distinct()
        if (missed.isEmpty()) return
        flashcardIds = missed.shuffled()
        index = 0
        _uiState.update { it.copy(outcomes = emptyList(), showRecap = false) }
        load()
    }

    companion object {
        private const val IDS_KEY = "training_ids"
        private const val INDEX_KEY = "training_index"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.flashcardRepository
                FlashcardTrainingViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getFlashcardUseCase = GetFlashcardUseCase(repository),
                    checkFlashcardAnswerUseCase = CheckFlashcardAnswerUseCase(),
                    reviewFlashcardUseCase = ReviewFlashcardUseCase(repository),
                    updateFlashcardUseCase = UpdateFlashcardUseCase(repository),
                    observeNetworkUseCase = AppContainer.observeNetworkUseCase()
                )
            }
        }
    }
}

// The other side of the card, only during the correction
internal fun FlashcardTrainingUiState.turned(): FlashcardTrainingUiState =
    if (canTurn) copy(questionShown = !questionShown) else this

// The template on its own line after the answer, or alone when nothing is written yet
internal fun withTemplate(answer: String, template: String): String =
    if (answer.isBlank()) template else answer.trimEnd() + "\n" + template
