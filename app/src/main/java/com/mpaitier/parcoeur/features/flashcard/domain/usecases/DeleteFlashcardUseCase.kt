package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository

class DeleteFlashcardUseCase(private val repository: FlashcardRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteFlashcard(id)
    }
}
