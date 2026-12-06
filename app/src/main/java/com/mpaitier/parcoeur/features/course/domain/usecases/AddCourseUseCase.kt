package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import java.util.UUID

class AddCourseUseCase(private val repository: CourseRepository) {
    /**
     * Creates a course from its name and saves it.
     *
     * Returns the created course so the screen can open it right after creation.
     *
     * @throws IllegalArgumentException if the name is empty or only contains whitespace
     */
    suspend operator fun invoke(
        name: String,
        color: Int = Course.DEFAULT_COLOR,
        numberedChapters: Boolean = false
    ): Course {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Course name must not be empty" }

        val course = Course(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            color = color,
            numberedChapters = numberedChapters
        )
        repository.addCourse(course)
        return course
    }
}
