package com.mpaitier.parcoeur.features.course.data.models

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PRIVATE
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
    val teachers: List<TeacherModel> = emptyList(),
    val isPublic: Boolean = false,
    // Copy of isPublic for the Firestore rules, like on chapters and definitions
    val visibility: String = VISIBILITY_PRIVATE,
    // Id of the library item it was copied from, empty otherwise
    val sourceId: String = "",
    // Year (document of "years") and period of the course
    val yearId: String = "",
    val period: Int = 0
)
