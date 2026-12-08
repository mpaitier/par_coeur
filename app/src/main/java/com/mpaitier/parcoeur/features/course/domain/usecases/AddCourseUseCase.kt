package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import java.util.UUID

class AddCourseUseCase(private val repository: CourseRepository) {
    /**
     * Creates a course from its name and saves it, in the year and period where it was typed.
     *
     * Returns the created course so the screen can open it right after creation.
     *
     * @throws IllegalArgumentException if the name is empty or only contains whitespace
     */
    suspend operator fun invoke(
        name: String,
        color: Int = Course.DEFAULT_COLOR,
        numberedChapters: Boolean = false,
        place: YearPlace = YearPlace.UNPLACED
    ): Course {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Course name must not be empty" }

        val course = Course(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            color = color,
            numberedChapters = numberedChapters,
            yearId = place.yearId,
            period = place.period
        )
        repository.addCourse(course)
        return course
    }
}
