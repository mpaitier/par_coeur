package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.FakeCourseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AddCourseUseCaseTest {

    @Test
    fun `added course appears in the list`() = runTest {
        // 1. Arrange
        val repository = FakeCourseRepository()
        val addCourse = AddCourseUseCase(repository)

        // 2. Act
        addCourse("Maths")

        // 3. Assert
        val courses = repository.getCourses().first()
        assertEquals(1, courses.size)
        assertEquals("Maths", courses[0].name)
    }
}
