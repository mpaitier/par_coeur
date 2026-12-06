package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// For each course, its closest deadline from today on. Past deadlines are ignored.
// Courses without upcoming deadline are absent from the map.
class GetNextDeadlinesUseCase(private val repository: DeadlineRepository) {
    operator fun invoke(today: LocalDate): Flow<Map<String, Deadline>> = repository.getAllDeadlines().map { deadlines ->
        deadlines
            .filter { !it.date.isBefore(today) }
            .groupBy { it.courseId }
            .mapValues { (_, courseDeadlines) -> courseDeadlines.minBy { it.date } }
    }
}
