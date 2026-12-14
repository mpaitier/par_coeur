package com.mpaitier.parcoeur.features.feedback.data.models

import kotlinx.serialization.Serializable

// Firestore collection "feedback": created by the user, never changed. The
// type is stored as its name.
@Serializable
data class FeedbackModel(
    val id: String,
    val type: String,
    val subject: String = "",
    val message: String,
    val contactEmail: String = "",
    val appVersion: String = "",
    val androidVersion: String = "",
    val device: String = "",
    val createdAt: Long = 0
)
