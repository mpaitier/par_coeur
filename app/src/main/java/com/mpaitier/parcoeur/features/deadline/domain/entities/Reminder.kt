package com.mpaitier.parcoeur.features.deadline.domain.entities

import java.time.LocalDate
import java.time.LocalDateTime

// A notification to send before a deadline. key identifies it among all the reminders.
data class Reminder(
    val key: String,
    val triggerAt: LocalDateTime,
    val deadlineTitle: String,
    val courseName: String,
    val deadlineDate: LocalDate,
    val daysBefore: Int
)
