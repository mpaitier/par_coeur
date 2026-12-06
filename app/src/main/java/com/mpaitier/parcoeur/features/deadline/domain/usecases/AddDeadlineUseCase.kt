package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import java.time.LocalDate

class AddDeadlineUseCase(private val repository: DeadlineRepository) {
    suspend operator fun invoke(
        courseId: String,
        title: String,
        date: LocalDate,
        chapterIds: List<String> = emptyList(),
        reminderDays: List<Int> = Deadline.DEFAULT_REMINDER_DAYS
    ): String {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Deadline title must not be blank" }
        return repository.addDeadline(
            courseId = courseId,
            title = trimmed,
            date = date,
            chapterIds = chapterIds.distinct(),
            reminderDays = normalizeReminderDays(reminderDays)
        )
    }
}

// Positive values only, without duplicates, the most distant reminder first
internal fun normalizeReminderDays(reminderDays: List<Int>): List<Int> =
    reminderDays.filter { it > 0 }.distinct().sortedDescending()
