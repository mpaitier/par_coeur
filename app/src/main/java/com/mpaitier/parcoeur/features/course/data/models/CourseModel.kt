package com.mpaitier.parcoeur.features.course.data.models

import kotlinx.serialization.Serializable

// Shape of a course in the data source. Mirrors the entity for now,
// will match the Firestore document in beta.
@Serializable
data class CourseModel(val id: String, val name: String)
