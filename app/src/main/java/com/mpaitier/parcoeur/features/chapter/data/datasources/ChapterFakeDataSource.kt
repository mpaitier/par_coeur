package com.mpaitier.parcoeur.features.chapter.data.datasources

import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.course.data.datasources.CourseFakeDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class ChapterFakeDataSource(initialChapters: List<ChapterModel> = SAMPLE_CHAPTERS) : ChapterDataSource {
    private val chapters = MutableStateFlow(initialChapters)

    override fun observeChapters(courseId: String): Flow<List<ChapterModel>> = chapters.map { list ->
        list.filter { it.courseId == courseId }
    }

    override fun observeChapter(id: String): Flow<ChapterModel?> = chapters.map { list ->
        list.firstOrNull { it.id == id }
    }

    override suspend fun insert(chapter: ChapterModel) {
        chapters.update { it + chapter }
    }

    override suspend fun updateTitle(id: String, title: String) {
        chapters.update { list -> list.map { if (it.id == id) it.copy(title = title) else it } }
    }

    override suspend fun delete(id: String) {
        chapters.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        // Ids shared with the sample definitions
        const val CELL_ID = "chapter-cell"
        const val CELL_DIVISION_ID = "chapter-cell-division"
        const val PERSONS_ID = "chapter-persons"
        const val OBLIGATIONS_ID = "chapter-obligations"

        val SAMPLE_CHAPTERS = listOf(
            ChapterModel(
                id = CELL_ID,
                courseId = CourseFakeDataSource.BIOLOGY_ID,
                title = "La cellule",
                position = 1
            ),
            ChapterModel(
                id = CELL_DIVISION_ID,
                courseId = CourseFakeDataSource.BIOLOGY_ID,
                title = "La division cellulaire",
                position = 2
            ),
            ChapterModel(
                id = PERSONS_ID,
                courseId = CourseFakeDataSource.LAW_ID,
                title = "Les personnes",
                position = 1
            ),
            ChapterModel(
                id = OBLIGATIONS_ID,
                courseId = CourseFakeDataSource.LAW_ID,
                title = "Les obligations",
                position = 2
            )
        )
    }
}
