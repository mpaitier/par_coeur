package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Deadlines of a course from today on, the closest first. Past ones are left out.
class GetUpcomingDeadlinesUseCase(private val repository: DeadlineRepository) {
    operator fun invoke(courseId: String, today: LocalDate): Flow<List<Deadline>> =
        repository.getAllDeadlines().map { deadlines ->
            deadlines
                .filter { it.courseId == courseId && !it.date.isBefore(today) }
                .sortedWith(compareBy({ it.date }, { it.title }))
        }
}
