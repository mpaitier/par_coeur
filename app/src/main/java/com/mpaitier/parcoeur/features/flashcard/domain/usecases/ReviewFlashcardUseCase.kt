package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository

// Saves the result of one flashcard as soon as the user judged it, so a
// series stopped halfway keeps what was done. clock gives the current time
// in epoch milliseconds; tests replace it.
class ReviewFlashcardUseCase(
    private val repository: FlashcardRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(flashcardId: String, result: FlashcardResult) {
        repository.recordReview(id = flashcardId, result = result, reviewedAt = clock())
    }
}
