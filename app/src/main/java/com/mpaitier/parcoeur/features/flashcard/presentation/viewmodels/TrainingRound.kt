package com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult

// One card of the round: the result it got, null when it is still to do, and the
// one it had before the round, null when it was never reviewed
data class RoundStep(val result: FlashcardResult? = null, val previous: FlashcardResult? = null) {
    val isDone: Boolean get() = result != null
}

// position is the index of the card in the round
data class FlashcardOutcome(
    val flashcardId: String,
    val question: String,
    val result: FlashcardResult,
    val position: Int = 0
) {
    val missed: Boolean get() = result == FlashcardResult.WRONG
}

// What the user did on a card, to show it again as it was left
internal data class TrainedCard(
    val answer: String = "",
    val isChecked: Boolean = false,
    val questionShown: Boolean = false,
    val hintShown: Boolean = false,
    val templateAdded: Boolean = false
)

// The steps of a round, in its order. lastResults are the last results saved for
// its cards, judged the cards judged since the screen was opened, by index: they
// keep the result they had before.
// The first doneBefore cards were done before the app was killed: their result
// is the one saved then.
internal fun roundSteps(
    lastResults: List<FlashcardResult?>,
    judged: Map<Int, RoundStep>,
    doneBefore: Int
): List<RoundStep> = lastResults.mapIndexed { index, last ->
    judged[index] ?: RoundStep(result = last.takeIf { index < doneBefore }, previous = last)
}

// Adds the result of a card, in place of the one it already had in the round
internal fun List<FlashcardOutcome>.withOutcome(outcome: FlashcardOutcome): List<FlashcardOutcome> =
    (filterNot { it.position == outcome.position } + outcome).sortedBy { it.position }
