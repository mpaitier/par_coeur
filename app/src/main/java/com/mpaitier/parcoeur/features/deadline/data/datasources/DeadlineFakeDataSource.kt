package com.mpaitier.parcoeur.features.deadline.data.datasources

import com.mpaitier.parcoeur.features.course.data.datasources.CourseFakeDataSource
import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DeadlineFakeDataSource(initialDeadlines: List<DeadlineModel> = sampleDeadlines(LocalDate.now())) :
    DeadlineDataSource {
    private val deadlines = MutableStateFlow(initialDeadlines)

    override fun observeDeadlines(): Flow<List<DeadlineModel>> = deadlines.asStateFlow()

    override fun observeDeadlines(courseId: String): Flow<List<DeadlineModel>> = deadlines.map { list ->
        list.filter { it.courseId == courseId }
    }

    override suspend fun insert(deadline: DeadlineModel) {
        deadlines.update { it + deadline }
    }

    override suspend fun update(id: String, title: String, date: String) {
        deadlines.update { list -> list.map { if (it.id == id) it.copy(title = title, date = date) else it } }
    }

    override suspend fun delete(id: String) {
        deadlines.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        // Dates relative to today, so the sample always has upcoming deadlines
        fun sampleDeadlines(today: LocalDate): List<DeadlineModel> = listOf(
            DeadlineModel(
                id = "deadline-biology-lab",
                courseId = CourseFakeDataSource.BIOLOGY_ID,
                title = "TP noté",
                date = today.plusDays(5).toString()
            ),
            DeadlineModel(
                id = "deadline-biology-exam",
                courseId = CourseFakeDataSource.BIOLOGY_ID,
                title = "Partiel",
                date = today.plusDays(12).toString()
            )
        )
    }
}
