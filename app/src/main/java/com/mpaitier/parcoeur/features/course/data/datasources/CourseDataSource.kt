package com.mpaitier.parcoeur.features.course.data.datasources

import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import kotlinx.coroutines.flow.Flow

// In memory for the alpha, Firestore in beta
interface CourseDataSource {
    fun observeCourses(): Flow<List<CourseModel>>

    suspend fun insert(course: CourseModel)

    // Replaces the course with the given id by the result of transform
    suspend fun update(id: String, transform: (CourseModel) -> CourseModel)

    suspend fun delete(id: String)
}
