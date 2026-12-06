package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Deadlines of a course, from the earliest to the latest
class GetDeadlinesUseCase(private val repository: DeadlineRepository) {
    operator fun invoke(courseId: String): Flow<List<Deadline>> =
        repository.getDeadlines(courseId).map { deadlines -> deadlines.sortedBy { it.date } }
}
