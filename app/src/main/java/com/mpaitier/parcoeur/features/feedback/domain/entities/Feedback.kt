package com.mpaitier.parcoeur.features.feedback.domain.entities

// Longest subject and message kept with a feedback
const val MAX_FEEDBACK_SUBJECT_LENGTH = 100
const val MAX_FEEDBACK_LENGTH = 2000

enum class FeedbackType {
    BUG,
    IDEA
}

// Version of the app and of the phone, sent with each feedback to understand a bug
data class DeviceInfo(val appVersion: String, val androidVersion: String, val device: String)

// A bug report or an idea sent from the settings. contactEmail is empty unless
// the user agreed to be contacted back.
data class Feedback(
    val id: String,
    val type: FeedbackType,
    val subject: String,
    val message: String,
    val contactEmail: String,
    val device: DeviceInfo,
    val createdAt: Long
)
