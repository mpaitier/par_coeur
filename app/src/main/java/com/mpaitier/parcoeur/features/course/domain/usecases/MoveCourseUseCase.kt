package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace

// Lists a course in another year or period; its chapters and progress follow it
class MoveCourseUseCase(private val repository: CourseRepository) {
    suspend operator fun invoke(courseId: String, place: YearPlace) {
        require(place.isUnplaced || place.period >= 1) { "A period starts at 1" }
        repository.moveCourse(courseId, place.yearId, place.period)
    }
}
