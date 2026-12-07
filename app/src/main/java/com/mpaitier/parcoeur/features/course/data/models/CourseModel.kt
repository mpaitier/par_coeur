package com.mpaitier.parcoeur.features.course.data.models

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import kotlinx.serialization.Serializable

// Shape of a course in the data source; will match the Firestore document in beta.
// The sort order is stored as text (the enum name).
@Serializable
data class CourseModel(
    val id: String,
    val name: String,
    val color: Int = Course.DEFAULT_COLOR,
    val numberedChapters: Boolean = false,
    val chapterSortOrder: String = "CREATION",
    val teachers: List<TeacherModel> = emptyList()
)
