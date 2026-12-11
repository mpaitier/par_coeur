package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardSortRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class GetFlashcardSortUseCase(private val repository: FlashcardSortRepository) {
    operator fun invoke(): Flow<FlashcardSort> = repository.getSort()
}

// Picking the order already used flips its direction
class SelectFlashcardSortUseCase(private val repository: FlashcardSortRepository) {
    suspend operator fun invoke(order: FlashcardSortOrder) {
        repository.setSort(repository.getSort().first().select(order))
    }
}
