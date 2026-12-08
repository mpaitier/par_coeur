package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.first

// A new chapter goes at the end of the course. It is public by default, so
// it is in the library right away when the course is. sourceId is the
// library item it is copied from, if any.
class AddChapterUseCase(private val repository: ChapterRepository, private val courseRepository: CourseRepository) {
    suspend operator fun invoke(courseId: String, title: String, sourceId: String = ""): String {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Chapter title must not be blank" }
        val lastPosition = repository.getChapters(courseId).first().maxOfOrNull { it.position } ?: 0
        val courseIsPublic = courseRepository.getCourseById(courseId).first()?.isPublic == true
        return repository.addChapter(
            courseId = courseId,
            title = trimmed,
            position = lastPosition + 1,
            isShared = courseIsPublic,
            sourceId = sourceId
        )
    }
}
