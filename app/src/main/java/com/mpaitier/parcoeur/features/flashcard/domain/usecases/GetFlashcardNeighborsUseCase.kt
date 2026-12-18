package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardNeighbors
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardPlace
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardSortRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// The flashcard shown and the ones around it in its chapter, sorted like the
// chapter list, the ends joined in a loop. flashcardId is the flashcard shown,
// which the arrows change; null while it does not exist.
class GetFlashcardNeighborsUseCase(
    private val repository: FlashcardRepository,
    private val sortRepository: FlashcardSortRepository,
    private val sortFlashcards: SortFlashcardsUseCase = SortFlashcardsUseCase()
) {
    operator fun invoke(flashcardId: Flow<String>): Flow<FlashcardPlace?> =
        combine(flashcardId, repository.getAllFlashcards(), sortRepository.getSort()) { id, all, sort ->
            val flashcard = all.firstOrNull { it.id == id } ?: return@combine null
            val siblings = sortFlashcards(all.filter { it.chapterId == flashcard.chapterId }, sort)
            val index = siblings.indexOfFirst { it.id == id }
            val looping = siblings.size > 1
            FlashcardPlace(
                flashcard = flashcard,
                neighbors = FlashcardNeighbors(
                    previousId = if (looping) siblings[(index - 1 + siblings.size) % siblings.size].id else null,
                    nextId = if (looping) siblings[(index + 1) % siblings.size].id else null,
                    position = index + 1,
                    total = siblings.size
                )
            )
        }
}
