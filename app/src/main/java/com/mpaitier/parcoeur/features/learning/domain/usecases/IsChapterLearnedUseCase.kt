package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.Mastery
import com.mpaitier.parcoeur.features.learning.domain.entities.masteryState
import kotlinx.coroutines.flow.first

// Whether every definition and every flashcard of a chapter is learned, like
// the "Appris" badge of its card. Asked right after a review.
class IsChapterLearnedUseCase(
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository
) {
    suspend operator fun invoke(chapterId: String): Boolean {
        val definitions = definitionRepository.getDefinitions(chapterId).first().map { it.level.masteryState }
        val flashcards = flashcardRepository.getFlashcards(chapterId).first().map { it.status }
        return Mastery((definitions + flashcards).groupingBy { it }.eachCount()).isAllLearned
    }
}
