package com.mpaitier.parcoeur.features.deadline.data.models

import kotlinx.serialization.Serializable

// date is an ISO-8601 string (2027-01-12)
@Serializable
data class DeadlineModel(
    val id: String,
    val courseId: String,
    val title: String,
    val date: String,
    val chapterIds: List<String> = emptyList(),
    val reminderDays: List<Int> = listOf(7)
)
