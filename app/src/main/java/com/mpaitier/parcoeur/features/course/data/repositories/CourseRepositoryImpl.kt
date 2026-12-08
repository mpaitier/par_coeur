package com.mpaitier.parcoeur.features.course.data.repositories

import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.course.data.datasources.CourseDataSource
import com.mpaitier.parcoeur.features.course.data.mappers.toEntity
import com.mpaitier.parcoeur.features.course.data.mappers.toModel
import com.mpaitier.parcoeur.features.course.data.models.TeacherModel
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CourseRepositoryImpl(private val dataSource: CourseDataSource) : CourseRepository {
    // French collation, so that "Économie" comes before "Histoire"
    private val collator = Collator.getInstance(Locale.FRENCH)

    // Courses sorted by name
    override fun getCourses(): Flow<List<Course>> = dataSource.observeCourses().map { models ->
        models.map { it.toEntity() }.sortedWith(compareBy(collator) { it.name })
    }

    override fun getCourseById(id: String): Flow<Course?> = dataSource.observeCourses().map { models ->
        models.firstOrNull { it.id == id }?.toEntity()
    }

    override suspend fun addCourse(course: Course) {
        dataSource.insert(course.toModel())
    }

    override suspend fun updateCourse(courseId: String, name: String, color: Int, numberedChapters: Boolean) {
        dataSource.update(courseId) { it.copy(name = name, color = color, numberedChapters = numberedChapters) }
    }

    override suspend fun updateChapterSortOrder(courseId: String, sortOrder: ChapterSortOrder) {
        dataSource.update(courseId) { it.copy(chapterSortOrder = sortOrder.name) }
    }

    override suspend fun updateTeachers(courseId: String, teachers: List<Teacher>) {
        dataSource.update(courseId) { model -> model.copy(teachers = teachers.map { TeacherModel(it.id, it.name) }) }
    }

    override suspend fun setVisibility(courseId: String, isPublic: Boolean) {
        dataSource.update(courseId) { it.copy(isPublic = isPublic, visibility = visibilityOf(isPublic)) }
    }

    override suspend fun moveCourse(courseId: String, yearId: String, period: Int) {
        dataSource.update(courseId) { it.copy(yearId = yearId, period = period) }
    }

    override suspend fun deleteCourse(courseId: String) {
        dataSource.delete(courseId)
    }
}
