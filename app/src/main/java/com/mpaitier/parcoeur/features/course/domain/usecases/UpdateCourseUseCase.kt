package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository

// Changes the name and the color of a course
class UpdateCourseUseCase(private val repository: CourseRepository) {
    suspend operator fun invoke(id: String, name: String, color: Int) {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Course name must not be blank" }
        repository.updateCourse(courseId = id, name = trimmed, color = color)
    }
}
