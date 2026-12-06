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
        const val PSY_ID = "course-psy"
        const val PYSCHOMOT_ID = "course-psychomot"
        const val PHYSIO_ID = "course-physio"

        val SAMPLE_COURSES = listOf(
            CourseModel(id = BIOLOGY_ID, name = "Biologie"),
            CourseModel(id = PSY_ID, name = "Psychologie"),
            CourseModel(id = PYSCHOMOT_ID, name = "Psychomotricité"),
            CourseModel(id = PHYSIO_ID, name = "Physionomie")
        )
    }
}
