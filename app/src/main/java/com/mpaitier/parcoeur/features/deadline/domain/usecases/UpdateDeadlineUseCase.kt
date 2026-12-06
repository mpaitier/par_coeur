package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import java.time.LocalDate

class UpdateDeadlineUseCase(private val repository: DeadlineRepository) {
    suspend operator fun invoke(
        id: String,
        title: String,
        date: LocalDate,
        chapterIds: List<String>,
        reminderDays: List<Int>
    ) {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Deadline title must not be blank" }
        repository.updateDeadline(
            id = id,
            title = trimmed,
            date = date,
            chapterIds = chapterIds.distinct(),
            reminderDays = normalizeReminderDays(reminderDays)
        )
    }
}
