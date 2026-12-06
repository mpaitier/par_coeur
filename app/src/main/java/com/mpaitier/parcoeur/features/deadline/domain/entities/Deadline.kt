package com.mpaitier.parcoeur.features.deadline.domain.entities

import java.time.LocalDate

// Exam, test or oral linked to a course.
// chapterIds lists the chapters to revise for it, reminderDays how many days before
// the date a notification is sent (7 by default), most distant first.
data class Deadline(
    val id: String,
    val courseId: String,
    val title: String,
    val date: LocalDate,
    val chapterIds: List<String> = emptyList(),
    val reminderDays: List<Int> = DEFAULT_REMINDER_DAYS
) {
    companion object {
        val DEFAULT_REMINDER_DAYS = listOf(7)
    }
}
