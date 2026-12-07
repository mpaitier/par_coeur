package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// Color of the course a screen belongs to, found from the course, one of its
// chapters or one of its definitions. null when the item does not exist.
class GetCourseColorUseCase(
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository
) {
    fun forCourse(courseId: String): Flow<Int?> = courseRepository.getCourseById(courseId).map { it?.color }

    fun forChapter(chapterId: String): Flow<Int?> =
        combine(chapterRepository.getAllChapters(), courseRepository.getCourses()) { chapters, courses ->
            val courseId = chapters.firstOrNull { it.id == chapterId }?.courseId
            courses.firstOrNull { it.id == courseId }?.color
        }

    fun forDefinition(definitionId: String): Flow<Int?> = combine(
        definitionRepository.getDefinition(definitionId),
        chapterRepository.getAllChapters(),
        courseRepository.getCourses()
    ) { definition, chapters, courses ->
        val courseId = chapters.firstOrNull { it.id == definition?.chapterId }?.courseId
        courses.firstOrNull { it.id == courseId }?.color
    }
}
