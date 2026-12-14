package com.mpaitier.parcoeur.features.feedback.data.mappers

import com.mpaitier.parcoeur.features.feedback.data.models.FeedbackModel
import com.mpaitier.parcoeur.features.feedback.domain.entities.Feedback

fun Feedback.toModel(): FeedbackModel = FeedbackModel(
    id = id,
    type = type.name,
    subject = subject,
    message = message,
    contactEmail = contactEmail,
    appVersion = device.appVersion,
    androidVersion = device.androidVersion,
    device = device.device,
    createdAt = createdAt
)
