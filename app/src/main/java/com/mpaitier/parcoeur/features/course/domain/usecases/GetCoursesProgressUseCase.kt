package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Learned definitions out of the total for each course, all chapters together.
// Courses without any definition are absent from the map.
class GetCoursesProgressUseCase(
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository
) {
    operator fun invoke(): Flow<Map<String, LearningProgress>> = combine(
        chapterRepository.getAllChapters(),
        definitionRepository.getAllDefinitions()
    ) { chapters, definitions ->
        val courseOfChapter = chapters.associate { it.id to it.courseId }
        definitions
            .groupBy { courseOfChapter[it.chapterId] }
            .filterKeys { it != null }
            .map { (courseId, courseDefinitions) ->
                courseId.orEmpty() to LearningProgress(
                    learned = courseDefinitions.count { it.level == LearningLevel.LEARNED },
                    total = courseDefinitions.size
                )
            }
            .toMap()
    }
}
