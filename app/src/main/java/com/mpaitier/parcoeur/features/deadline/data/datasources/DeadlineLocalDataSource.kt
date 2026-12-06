package com.mpaitier.parcoeur.features.deadline.data.datasources

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DeadlineLocalDataSource(private val store: ListStore<DeadlineModel>) : DeadlineDataSource {

    override fun observeDeadlines(): Flow<List<DeadlineModel>> = store.items

    override fun observeDeadlines(courseId: String): Flow<List<DeadlineModel>> = store.items.map { list ->
        list.filter { it.courseId == courseId }
    }

    override suspend fun insert(deadline: DeadlineModel) {
        store.update { it + deadline }
    }

    override suspend fun update(predicate: (DeadlineModel) -> Boolean, transform: (DeadlineModel) -> DeadlineModel) {
        store.update { list -> list.map { if (predicate(it)) transform(it) else it } }
    }

    override suspend fun delete(id: String) {
        store.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        // Dates relative to today, so the sample always has upcoming deadlines
        fun sampleDeadlines(today: LocalDate): List<DeadlineModel> = listOf(
            DeadlineModel(
                id = "deadline-biology-lab",
                courseId = CourseLocalDataSource.BIOLOGY_ID,
                title = "TP noté",
                date = today.plusDays(5).toString(),
                chapterIds = listOf(ChapterLocalDataSource.CELL_ID)
            ),
            DeadlineModel(
                id = "deadline-biology-exam",
                courseId = CourseLocalDataSource.BIOLOGY_ID,
                title = "Partiel",
                date = today.plusDays(12).toString(),
                chapterIds = listOf(ChapterLocalDataSource.CELL_ID, ChapterLocalDataSource.CELL_DIVISION_ID),
                reminderDays = listOf(7, 1)
            ),
            DeadlineModel(
                id = "deadline-law-oral",
                courseId = CourseLocalDataSource.LAW_ID,
                title = "Oral",
                date = today.minusDays(3).toString()
            ),
            DeadlineModel(
                id = "deadline-law-exam",
                courseId = CourseLocalDataSource.LAW_ID,
                title = "Examen final",
                date = today.plusDays(30).toString(),
                chapterIds = listOf(ChapterLocalDataSource.PERSONS_ID, ChapterLocalDataSource.OBLIGATIONS_ID)
            )
        )
    }
}
