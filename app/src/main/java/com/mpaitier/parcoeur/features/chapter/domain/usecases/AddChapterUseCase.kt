package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.first

// A new chapter goes at the end of the course. It is public by default, so
// it is in the library right away when the course is. sourceId is the
// library item it is copied from, if any. teacherIds are chosen among the
// teachers of the course: the others are left out, and the order is the one
// of the course.
class AddChapterUseCase(private val repository: ChapterRepository, private val courseRepository: CourseRepository) {
    suspend operator fun invoke(
        courseId: String,
        title: String,
        sourceId: String = "",
        teacherIds: List<String> = emptyList()
    ): String {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Chapter title must not be blank" }
        val lastPosition = repository.getChapters(courseId).first().maxOfOrNull { it.position } ?: 0
        val course = courseRepository.getCourseById(courseId).first()
        return repository.addChapter(
            courseId = courseId,
            title = trimmed,
            position = lastPosition + 1,
            isShared = course?.isPublic == true,
            sourceId = sourceId,
            teacherIds = course?.teachers.orEmpty().map { it.id }.filter { it in teacherIds }
        )
    }
}
