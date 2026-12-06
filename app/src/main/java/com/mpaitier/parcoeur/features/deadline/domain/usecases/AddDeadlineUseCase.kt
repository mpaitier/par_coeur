package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import java.time.LocalDate

class AddDeadlineUseCase(private val repository: DeadlineRepository) {
    suspend operator fun invoke(courseId: String, title: String, date: LocalDate): String {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Deadline title must not be blank" }
        return repository.addDeadline(courseId = courseId, title = trimmed, date = date)
    }
}
