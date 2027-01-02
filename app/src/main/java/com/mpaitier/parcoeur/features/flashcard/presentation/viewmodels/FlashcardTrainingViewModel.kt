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
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.CheckFlashcardAnswerUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.CorrectReviewUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardsByIdUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.ReviewFlashcardUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.IsChapterLearnedUseCase
import com.mpaitier.parcoeur.features.network.domain.usecases.ObserveNetworkUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// isChecked: the answer was validated, the card shows the expected answer.
// isExact: the answer is exactly the expected text, right without asking.
// leaving is the result given to the card, while it leaves the screen.
// cardKey changes with each new card, which then comes down from the top.
// hintShown: the user looked at the hint, a right answer then counts as HINT.
// questionShown: the question is shown again during the correction.
// templateAdded: the answer template was added to the answer, once per card.
// steps are the cards of the round with their results, in its order.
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
    val steps: List<RoundStep> = emptyList(),
    // Results of the round so far, in its order, and whether the recap is shown
    val outcomes: List<FlashcardOutcome> = emptyList(),
    val showRecap: Boolean = false,
    val isLoading: Boolean = true
) {
    // The verdict already given to this card in the round, which can be changed
    val result: FlashcardResult? get() = steps.getOrNull(position - 1)?.result

    // Last result of this card before the round
    val previousResult: FlashcardResult? get() = steps.getOrNull(position - 1)?.previous

    // The cards already judged can be opened again, then left without judging them
    val canGoBack: Boolean get() = position > 1 && leaving == null
    val canGoForward: Boolean get() = result != null && leaving == null

    // Cards still to judge, the one on screen included
    val remaining: Int get() = steps.count { !it.isDone }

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

class FlashcardTrainingViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val getFlashcardsByIdUseCase: GetFlashcardsByIdUseCase,
    private val checkFlashcardAnswerUseCase: CheckFlashcardAnswerUseCase,
    private val reviewFlashcardUseCase: ReviewFlashcardUseCase,
    private val correctReviewUseCase: CorrectReviewUseCase,
    private val isChapterLearnedUseCase: IsChapterLearnedUseCase,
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

    // The review just saved completed the chapter: confetti, until they are gone
    private val _showConfetti = MutableStateFlow(false)
    val showConfetti: StateFlow<Boolean> = _showConfetti.asStateFlow()

    // Empty until the first flashcards are received
    private var flashcards: Map<String, Flashcard> = emptyMap()

    // What was done on the cards of the round, by index: they can be opened again
    private val cards = mutableMapOf<Int, TrainedCard>()
    private val judged = mutableMapOf<Int, RoundStep>()
    private var doneBefore = index

    init {
        viewModelScope.launch {
            getFlashcardsByIdUseCase().collect { byId ->
                flashcards = byId
                if (_uiState.value.flashcard == null) showCard() else refresh()
            }
        }
    }

    private fun steps(): List<RoundStep> = roundSteps(
        lastResults = flashcardIds.map { id -> flashcards[id]?.reviews?.lastOrNull()?.result },
        judged = judged,
        doneBefore = doneBefore
    )

    // Shows the card of the current index, as it was left if it was already opened
    private fun showCard() {
        val ids = flashcardIds
        val flashcard = flashcards[ids[index]]
        val card = cards[index] ?: TrainedCard()
        _uiState.update {
            FlashcardTrainingUiState(
                flashcard = flashcard,
                answer = card.answer,
                isChecked = card.isChecked,
                isExact = card.isChecked && flashcard != null && isExact(flashcard, card.answer),
                questionShown = card.questionShown,
                hintShown = card.hintShown,
                templateAdded = card.templateAdded,
                cardKey = it.cardKey + 1,
                position = index + 1,
                total = ids.size,
                steps = steps(),
                outcomes = it.outcomes,
                isLoading = false
            )
        }
    }

    // The flashcards changed: a result just saved, or the editor opened from the
    // correction. Same card and same answer, compared again: fixing the expected
    // answer can make it exact.
    private fun refresh() {
        _uiState.update {
            val flashcard = flashcards[it.flashcard?.id]
            it.copy(
                flashcard = flashcard,
                isExact = it.isChecked && flashcard != null && isExact(flashcard, it.answer),
                steps = steps()
            )
        }
    }

    private fun isExact(flashcard: Flashcard, answer: String): Boolean =
        checkFlashcardAnswerUseCase(expected = flashcard.answer, given = answer)

    private fun keepCard() {
        val state = _uiState.value
        cards[index] = TrainedCard(
            answer = state.answer,
            isChecked = state.isChecked,
            questionShown = state.questionShown,
            hintShown = state.hintShown,
            templateAdded = state.templateAdded
        )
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
        _uiState.value = state.copy(isChecked = true, isExact = isExact(flashcard, state.answer))
    }

    // Shows the question again during the correction, then the answer
    fun turnCard() {
        _uiState.update { it.turned() }
    }

    // Saves the result right away, then lets the card leave the screen. A right
    // answer found with the hint is saved as HINT. On a card already judged in the
    // round, the new verdict replaces the first one.
    fun judge(result: FlashcardResult) {
        val state = _uiState.value
        val flashcard = state.flashcard ?: return
        if (!state.isChecked || state.leaving != null) return
        val saved = if (result == FlashcardResult.RIGHT) state.rightResult else result
        val given = state.result
        val wasLearned = flashcard.status == FlashcardStatus.RIGHT
        judged[index] = RoundStep(result = saved, previous = state.previousResult)
        val outcome = FlashcardOutcome(flashcard.id, flashcard.question, saved, position = index)
        _uiState.value = state.copy(
            leaving = saved,
            steps = steps(),
            outcomes = state.outcomes.withOutcome(outcome)
        )
        viewModelScope.launch {
            if (given == null) {
                reviewFlashcardUseCase(flashcard.id, saved)
            } else if (given != saved) {
                correctReviewUseCase(flashcard.id, saved)
            }
            // Only the review that makes the difference: training a learned flashcard does not count
            if (!wasLearned && saved == FlashcardResult.RIGHT && isChapterLearnedUseCase(flashcard.chapterId)) {
                _showConfetti.value = true
            }
        }
    }

    // Called once the card has left: the next one, or the recap at the end
    fun next() {
        if (_uiState.value.leaving != null) advance()
    }

    private fun advance() {
        keepCard()
        if (index < flashcardIds.lastIndex) {
            index += 1
            showCard()
        } else {
            _uiState.update { it.copy(showRecap = true) }
        }
    }

    // Opens the card before, as it was left; from the recap, the last card
    fun goBack() {
        val state = _uiState.value
        if (!state.showRecap) {
            if (!state.canGoBack) return
            keepCard()
            index -= 1
        }
        showCard()
    }

    // From a card already judged, without judging it again
    fun goForward() {
        if (_uiState.value.canGoForward) advance()
    }

    // A new round with the missed cards only, in a new random order
    fun retryMissed() {
        val missed = _uiState.value.outcomes.filter { it.missed }.map { it.flashcardId }.distinct()
        if (missed.isEmpty()) return
        flashcardIds = missed.shuffled()
        index = 0
        cards.clear()
        judged.clear()
        doneBefore = 0
        _uiState.update { it.copy(outcomes = emptyList()) }
        showCard()
    }

    fun endConfetti() {
        _showConfetti.value = false
    }

    companion object {
        private const val IDS_KEY = "training_ids"
        private const val INDEX_KEY = "training_index"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.flashcardRepository
                FlashcardTrainingViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getFlashcardsByIdUseCase = GetFlashcardsByIdUseCase(repository),
                    checkFlashcardAnswerUseCase = CheckFlashcardAnswerUseCase(),
                    reviewFlashcardUseCase = ReviewFlashcardUseCase(repository),
                    correctReviewUseCase = CorrectReviewUseCase(repository),
                    isChapterLearnedUseCase = IsChapterLearnedUseCase(AppContainer.definitionRepository, repository),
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
