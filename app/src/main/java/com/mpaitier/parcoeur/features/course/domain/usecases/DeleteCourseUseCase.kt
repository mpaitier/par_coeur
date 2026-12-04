package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository

class DeleteCourseUseCase(private val courseRepository: CourseRepository) {
    suspend operator fun invoke(id: String) {
        courseRepository.deleteCourse(id)
    }
}
