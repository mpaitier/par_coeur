package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.Flow

class GetCourseUseCase(private val repository: CourseRepository) {
    operator fun invoke(id: String): Flow<Course?> = repository.getCourseById(id)
}
