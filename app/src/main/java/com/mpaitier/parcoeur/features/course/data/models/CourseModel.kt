package com.mpaitier.parcoeur.features.course.data.models

import com.mpaitier.parcoeur.features.course.domain.entities.Course
import kotlinx.serialization.Serializable

// Shape of a course in the data source. Mirrors the entity for now,
// will match the Firestore document in beta.
@Serializable
data class CourseModel(val id: String, val name: String, val color: Int = Course.DEFAULT_COLOR)
