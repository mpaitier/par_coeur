package com.mpaitier.parcoeur.features.feedback.domain.usecases

import com.mpaitier.parcoeur.features.feedback.domain.entities.DeviceInfo
import com.mpaitier.parcoeur.features.feedback.domain.entities.Feedback
import com.mpaitier.parcoeur.features.feedback.domain.entities.FeedbackType
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_LENGTH
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_SUBJECT_LENGTH
import com.mpaitier.parcoeur.features.feedback.domain.repositories.FeedbackRepository
import java.util.UUID

// Sends a bug report or an idea with the version of the app and of the phone.
// contactEmail is kept only when the user agreed to be contacted back. false
// when the subject or the message is empty.
class SendFeedbackUseCase(
    private val repository: FeedbackRepository,
    private val device: DeviceInfo,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(type: FeedbackType, subject: String, message: String, contactEmail: String?): Boolean {
        val title = subject.trim().take(MAX_FEEDBACK_SUBJECT_LENGTH)
        val text = message.trim().take(MAX_FEEDBACK_LENGTH)
        if (title.isEmpty() || text.isEmpty()) return false
        repository.addFeedback(
            Feedback(
                id = UUID.randomUUID().toString(),
                type = type,
                subject = title,
                message = text,
                contactEmail = contactEmail?.trim().orEmpty(),
                device = device,
                createdAt = clock()
            )
        )
        return true
    }
}
