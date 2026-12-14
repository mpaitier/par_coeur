package com.mpaitier.parcoeur.features.feedback.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.feedback.data.mappers.toModel
import com.mpaitier.parcoeur.features.feedback.data.models.FeedbackModel
import com.mpaitier.parcoeur.features.feedback.domain.entities.Feedback
import com.mpaitier.parcoeur.features.feedback.domain.repositories.FeedbackRepository

// Writes go through a ListStore: Firestore in the app, memory in tests. The
// write waits in the Firestore cache when offline.
class FeedbackRepositoryImpl(private val store: ListStore<FeedbackModel>) : FeedbackRepository {
    override suspend fun addFeedback(feedback: Feedback) {
        store.update { it + feedback.toModel() }
    }
}
