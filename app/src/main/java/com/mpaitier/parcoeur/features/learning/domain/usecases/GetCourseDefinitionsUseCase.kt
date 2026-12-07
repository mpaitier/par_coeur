package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Definitions of every chapter of a course
class GetCourseDefinitionsUseCase(
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository
) {
    operator fun invoke(courseId: String): Flow<List<Definition>> =
        combine(chapterRepository.getChapters(courseId), definitionRepository.getAllDefinitions()) {
                chapters,
                definitions
            ->
            val chapterIds = chapters.mapTo(HashSet()) { it.id }
            definitions.filter { it.chapterId in chapterIds }
        }
}
