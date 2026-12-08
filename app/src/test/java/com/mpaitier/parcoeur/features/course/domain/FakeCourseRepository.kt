package com.mpaitier.parcoeur.features.course.domain

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory CourseRepository used to test use cases without the data layer.
 */
class FakeCourseRepository : CourseRepository {

    private val courses = MutableStateFlow<List<Course>>(emptyList())

    override fun getCourses(): Flow<List<Course>> = courses

    override fun getCourseById(id: String): Flow<Course?> = courses.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun addCourse(course: Course) {
        courses.value = courses.value + course
    }

    override suspend fun updateCourse(courseId: String, name: String, color: Int, numberedChapters: Boolean) {
        courses.value = courses.value.map {
            if (it.id == courseId) it.copy(name = name, color = color, numberedChapters = numberedChapters) else it
        }
    }

    override suspend fun updateChapterSortOrder(courseId: String, sortOrder: ChapterSortOrder) {
        courses.value = courses.value.map { if (it.id == courseId) it.copy(chapterSortOrder = sortOrder) else it }
    }

    override suspend fun updateTeachers(courseId: String, teachers: List<Teacher>) {
        courses.value = courses.value.map { if (it.id == courseId) it.copy(teachers = teachers) else it }
    }

    override suspend fun setVisibility(courseId: String, isPublic: Boolean) {
        courses.value = courses.value.map { if (it.id == courseId) it.copy(isPublic = isPublic) else it }
    }

    override suspend fun moveCourse(courseId: String, yearId: String, period: Int) {
        courses.value = courses.value.map { if (it.id == courseId) it.copy(yearId = yearId, period = period) else it }
    }

    override suspend fun deleteCourse(courseId: String) {
        courses.value = courses.value.filterNot { it.id == courseId }
    }
}
