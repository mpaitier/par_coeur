package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import kotlinx.coroutines.flow.Flow

class GetFlashcardUseCase(private val repository: FlashcardRepository) {
    operator fun invoke(id: String): Flow<Flashcard?> = repository.getFlashcard(id)
}
