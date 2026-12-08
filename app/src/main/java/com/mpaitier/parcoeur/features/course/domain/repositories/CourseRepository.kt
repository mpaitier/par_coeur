// ============================================================================
// COURSE REPOSITORY (INTERFACE)
// ============================================================================
package com.mpaitier.parcoeur.features.course.domain.repositories

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun getCourses(): Flow<List<Course>>
    fun getCourseById(id: String): Flow<Course?>

    suspend fun addCourse(course: Course)

    // Changes the name, the color and the chapter numbering
    suspend fun updateCourse(courseId: String, name: String, color: Int, numberedChapters: Boolean)

    suspend fun updateChapterSortOrder(courseId: String, sortOrder: ChapterSortOrder)

    suspend fun updateTeachers(courseId: String, teachers: List<Teacher>)

    suspend fun setVisibility(courseId: String, isPublic: Boolean)

    // Lists the course in another year or period
    suspend fun moveCourse(courseId: String, yearId: String, period: Int)

    suspend fun deleteCourse(courseId: String)
}
