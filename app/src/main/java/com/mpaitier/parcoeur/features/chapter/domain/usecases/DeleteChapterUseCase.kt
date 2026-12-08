package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import kotlinx.coroutines.flow.first

// Deleting a chapter also deletes its definitions and flashcards, and removes it from the deadlines
class DeleteChapterUseCase(
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository,
    private val deadlineRepository: DeadlineRepository,
    private val flashcardRepository: FlashcardRepository
) {
    suspend operator fun invoke(id: String) {
        deadlineRepository.removeChapter(id)
        definitionRepository.getDefinitions(id).first().forEach { definitionRepository.deleteDefinition(it.id) }
        flashcardRepository.getFlashcards(id).first().forEach { flashcardRepository.deleteFlashcard(it.id) }
        chapterRepository.deleteChapter(id)
    }
}
