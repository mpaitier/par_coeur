// ============================================================================
// COURSE REPOSITORY (INTERFACE)
// ============================================================================
package com.mpaitier.parcoeur.features.course.domain.repositories

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun getCourses(): Flow<List<Course>>
    fun getCourseById(id: String): Flow<Course?>

    suspend fun addCourse(course: Course)

    // Changes the name and the color
    suspend fun updateCourse(courseId: String, name: String, color: Int)

    suspend fun deleteCourse(courseId: String)
}
