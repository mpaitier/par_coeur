package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import kotlinx.coroutines.flow.first

// A new definition is public by default: in the library right away when its chapter is.
// sourceId is the library item it is copied from, if any. images are already stored
// (see PrepareImagesUseCase).
class AddDefinitionUseCase(
    private val repository: DefinitionRepository,
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(
        chapterId: String,
        term: String,
        content: String,
        sourceId: String = "",
        images: List<ElementImage> = emptyList()
    ): String {
        val trimmedTerm = term.trim()
        val trimmedContent = content.trim()
        require(trimmedTerm.isNotEmpty()) { "Term must not be blank" }
        require(trimmedContent.isNotEmpty()) { "Content must not be blank" }
        val chapterIsShared = chapterRepository.getChapter(chapterId).first()?.isShared == true
        return repository.addDefinition(
            chapterId = chapterId,
            term = trimmedTerm,
            content = trimmedContent,
            isShared = chapterIsShared,
            sourceId = sourceId,
            images = images
        )
    }
}
