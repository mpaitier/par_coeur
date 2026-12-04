package com.mpaitier.parcoeur.features.course.data.datasources

import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Data lives only while the app process is alive
class CourseFakeDataSource(initialCourses: List<CourseModel> = SAMPLE_COURSES) : CourseDataSource {
    private val courses = MutableStateFlow(initialCourses)

    override fun observeCourses(): Flow<List<CourseModel>> = courses.asStateFlow()

    override suspend fun insert(course: CourseModel) {
        courses.update { it + course }
    }

    override suspend fun update(course: CourseModel) {
        courses.update { list -> list.map { if (it.id == course.id) course else it } }
    }

    override suspend fun delete(id: String) {
        courses.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        // Ids shared with the sample chapters and deadlines
        const val BIOLOGY_ID = "course-biology"
        const val LAW_ID = "course-law"
        const val HISTORY_ID = "course-history"

        val SAMPLE_COURSES = listOf(
            CourseModel(id = BIOLOGY_ID, name = "Biologie cellulaire"),
            CourseModel(id = LAW_ID, name = "Droit civil"),
            CourseModel(id = HISTORY_ID, name = "Histoire contemporaine")
        )
    }
}
