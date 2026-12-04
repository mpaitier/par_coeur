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

    suspend fun renameCourse(courseId: String, name: String)

    suspend fun deleteCourse(courseId: String)
}
