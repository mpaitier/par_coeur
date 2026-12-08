package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.year.domain.repositories.LastPlaceRepository
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import kotlinx.coroutines.flow.first

// Deleting a year deletes its courses, with their chapters, definitions and deadlines
class DeleteYearUseCase(
    private val repository: YearRepository,
    private val courseRepository: CourseRepository,
    private val deleteCourse: DeleteCourseUseCase,
    private val lastPlaceRepository: LastPlaceRepository
) {
    suspend operator fun invoke(id: String) {
        courseRepository.getCourses().first()
            .filter { it.yearId == id }
            .forEach { deleteCourse(it.id) }
        repository.deleteYear(id)
        if (lastPlaceRepository.get()?.yearId == id) lastPlaceRepository.clear()
    }
}
