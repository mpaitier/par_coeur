package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Courses of one period of a year, sorted by name. YearPlace.UNPLACED gives
// the courses that belong to no year yet.
class GetPlaceCoursesUseCase(private val repository: CourseRepository) {
    operator fun invoke(place: YearPlace): Flow<List<Course>> = repository.getCourses().map { courses ->
        if (place.isUnplaced) {
            courses.filter { it.yearId.isEmpty() }
        } else {
            courses.filter { it.yearId == place.yearId && it.period == place.period }
        }
    }
}
