package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.first

// Changes the name, the color and the chapter numbering of a course.
// Turning numbering off also leaves the "by number" sort, which no longer makes sense.
class UpdateCourseUseCase(private val repository: CourseRepository) {
    suspend operator fun invoke(id: String, name: String, color: Int, numberedChapters: Boolean) {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Course name must not be blank" }
        repository.updateCourse(courseId = id, name = trimmed, color = color, numberedChapters = numberedChapters)
        val course = repository.getCourseById(id).first()
        if (!numberedChapters && course?.chapterSortOrder == ChapterSortOrder.NUMBER) {
            repository.updateChapterSortOrder(id, ChapterSortOrder.CREATION)
        }
    }
}
