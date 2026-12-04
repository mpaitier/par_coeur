package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository

class RenameCourseUseCase(private val repository: CourseRepository) {
    suspend operator fun invoke(id: String, name: String) {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Course name must not be blank" }
        repository.renameCourse(courseId = id, name = trimmed)
    }
}
