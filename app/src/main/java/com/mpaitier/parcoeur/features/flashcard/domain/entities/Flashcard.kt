package com.mpaitier.parcoeur.features.flashcard.domain.entities

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

// How the user judged their answer to a flashcard. HINT is a right answer
// found after looking at the hint.
enum class FlashcardResult {
    WRONG,
    ALMOST,
    HINT,
    RIGHT
}

// One revision of a flashcard: the result and its time (epoch milliseconds)
data class FlashcardReview(val result: FlashcardResult, val reviewedAt: Long)

// Last result of a flashcard, or NEW when it was never reviewed. The
// exercise keeps the flashcards by this status.
enum class FlashcardStatus {
    NEW,
    WRONG,
    ALMOST,
    HINT,
    RIGHT
}

// A question on one side, its answer on the other. reviews is the history of
// the user, oldest first. Like a definition, isPublic is the choice made on
// the flashcard and isShared tells whether it is really in the library.
// createdAt is the creation time in epoch milliseconds, 0 for the flashcards
// created before it was recorded. images go with the question. hint is a clue
// the user can look at while training, answerTemplate the generic part of the
// answer that can be added to their answer; both are empty when not written.
data class Flashcard(
    val id: String,
    val chapterId: String,
    val question: String,
    val answer: String,
    val reviews: List<FlashcardReview> = emptyList(),
    val isPublic: Boolean = true,
    val isShared: Boolean = false,
    // Id of the library item it was copied from; empty when the user created it
    val sourceId: String = "",
    val createdAt: Long = 0L,
    val images: List<ElementImage> = emptyList(),
    val hint: String = "",
    val answerTemplate: String = ""
) {
    val lastReviewedAt: Long? get() = reviews.lastOrNull()?.reviewedAt

    val status: FlashcardStatus
        get() = when (reviews.lastOrNull()?.result) {
            null -> FlashcardStatus.NEW
            FlashcardResult.WRONG -> FlashcardStatus.WRONG
            FlashcardResult.ALMOST -> FlashcardStatus.ALMOST
            FlashcardResult.HINT -> FlashcardStatus.HINT
            FlashcardResult.RIGHT -> FlashcardStatus.RIGHT
        }

    // The last results shown by the history arrow, oldest first
    val recentResults: List<FlashcardResult> get() = reviews.takeLast(HISTORY_SIZE).map { it.result }

    companion object {
        const val HISTORY_SIZE = 4
    }
}
