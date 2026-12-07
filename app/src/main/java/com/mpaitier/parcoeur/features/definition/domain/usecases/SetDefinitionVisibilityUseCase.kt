package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.first

// A public definition is only in the library when its chapter is shared
class SetDefinitionVisibilityUseCase(
    private val definitionRepository: DefinitionRepository,
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(definitionId: String, isPublic: Boolean) {
        val definition = definitionRepository.getDefinition(definitionId).first() ?: return
        val chapterIsShared = chapterRepository.getChapter(definition.chapterId).first()?.isShared == true
        definitionRepository.setVisibility(definitionId, isPublic, chapterIsShared && isPublic)
    }
}
