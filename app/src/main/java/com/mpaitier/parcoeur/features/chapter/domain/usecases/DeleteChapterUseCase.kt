package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.first

// Deleting a chapter also deletes its definitions
class DeleteChapterUseCase(
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository
) {
    suspend operator fun invoke(id: String) {
        definitionRepository.getDefinitions(id).first().forEach { definitionRepository.deleteDefinition(it.id) }
        chapterRepository.deleteChapter(id)
    }
}
