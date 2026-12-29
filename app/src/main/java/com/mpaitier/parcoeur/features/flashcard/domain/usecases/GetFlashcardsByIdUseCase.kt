package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Every flashcard by its id, for a round of flashcards from any chapter
class GetFlashcardsByIdUseCase(private val repository: FlashcardRepository) {
    operator fun invoke(): Flow<Map<String, Flashcard>> =
        repository.getAllFlashcards().map { list -> list.associateBy { it.id } }
}
