package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository

// Changes the verdict of a flashcard already judged in the round, when the user
// goes back to it: its last review is corrected, not followed by another one
class CorrectReviewUseCase(private val repository: FlashcardRepository) {
    suspend operator fun invoke(flashcardId: String, result: FlashcardResult) {
        repository.correctLastReview(id = flashcardId, result = result)
    }
}
