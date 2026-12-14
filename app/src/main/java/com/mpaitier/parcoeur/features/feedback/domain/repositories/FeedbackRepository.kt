package com.mpaitier.parcoeur.features.feedback.domain.repositories

import com.mpaitier.parcoeur.features.feedback.domain.entities.Feedback

// Feedback sent by the signed-in user, read from the Firebase console
interface FeedbackRepository {
    suspend fun addFeedback(feedback: Feedback)
}
