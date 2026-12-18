package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardNeighbors
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardSortRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// The flashcards around one of them in its chapter, sorted like the chapter
// list; null while the flashcard does not exist
class GetFlashcardNeighborsUseCase(
    private val repository: FlashcardRepository,
    private val sortRepository: FlashcardSortRepository,
    private val sortFlashcards: SortFlashcardsUseCase = SortFlashcardsUseCase()
) {
    operator fun invoke(flashcardId: String): Flow<FlashcardNeighbors?> =
        combine(repository.getAllFlashcards(), sortRepository.getSort()) { all, sort ->
            val flashcard = all.firstOrNull { it.id == flashcardId } ?: return@combine null
            val siblings = sortFlashcards(all.filter { it.chapterId == flashcard.chapterId }, sort)
            val index = siblings.indexOfFirst { it.id == flashcardId }
            FlashcardNeighbors(
                previousId = siblings.getOrNull(index - 1)?.id,
                nextId = siblings.getOrNull(index + 1)?.id,
                position = index + 1,
                total = siblings.size
            )
        }
}
