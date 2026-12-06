package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Learned definitions out of the total for each chapter.
// Chapters without any definition are absent from the map.
class GetChaptersProgressUseCase(private val definitionRepository: DefinitionRepository) {
    operator fun invoke(): Flow<Map<String, LearningProgress>> =
        definitionRepository.getAllDefinitions().map { definitions ->
            definitions.groupBy { it.chapterId }.mapValues { (_, chapterDefinitions) ->
                LearningProgress(
                    learned = chapterDefinitions.count { it.level == LearningLevel.LEARNED },
                    total = chapterDefinitions.size
                )
            }
        }
}
