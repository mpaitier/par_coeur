package com.mpaitier.parcoeur.features.course.data.datasources

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import kotlinx.coroutines.flow.Flow

// Reads and writes go through a ListStore: SharedPreferences in the app, memory in tests
class CourseLocalDataSource(private val store: ListStore<CourseModel>) : CourseDataSource {

    override fun observeCourses(): Flow<List<CourseModel>> = store.items

    override suspend fun insert(course: CourseModel) {
        store.update { it + course }
    }

    override suspend fun update(id: String, transform: (CourseModel) -> CourseModel) {
        store.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    override suspend fun delete(id: String) {
        store.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        // Ids shared with the sample chapters and deadlines
        const val BIOLOGY_ID = "course-biology"
        const val LAW_ID = "course-law"
        const val HISTORY_ID = "course-history"

        val SAMPLE_COURSES = listOf(
            CourseModel(id = BIOLOGY_ID, name = "Biologie cellulaire", color = 0xFF4CAF50.toInt()),
            CourseModel(id = LAW_ID, name = "Droit civil", color = 0xFF3F51B5.toInt()),
            CourseModel(id = HISTORY_ID, name = "Histoire contemporaine", color = 0xFFFF9800.toInt())
        )
    }
}
