package com.mpaitier.parcoeur.features.chapter.data.datasources

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChapterLocalDataSource(private val store: ListStore<ChapterModel>) : ChapterDataSource {

    override fun observeAllChapters(): Flow<List<ChapterModel>> = store.items

    override fun observeChapters(courseId: String): Flow<List<ChapterModel>> = store.items.map { list ->
        list.filter { it.courseId == courseId }
    }

    override fun observeChapter(id: String): Flow<ChapterModel?> = store.items.map { list ->
        list.firstOrNull { it.id == id }
    }

    override suspend fun insert(chapter: ChapterModel) {
        store.update { it + chapter }
    }

    override suspend fun updateTitle(id: String, title: String) {
        store.update { list -> list.map { if (it.id == id) it.copy(title = title) else it } }
    }

    override suspend fun updatePositions(positions: Map<String, Int>) {
        store.update { list ->
            list.map { chapter ->
                positions[chapter.id]?.let { chapter.copy(position = it) }
                    ?: chapter
            }
        }
    }

    override suspend fun updateTeachers(id: String, teacherIds: List<String>) {
        store.update { list -> list.map { if (it.id == id) it.copy(teacherIds = teacherIds) else it } }
    }

    override suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String) {
        store.update { list ->
            list.map { if (it.id == id) it.copy(isPublic = isPublic, visibility = visibility) else it }
        }
    }

    override suspend fun delete(id: String) {
        store.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        // Ids shared with the sample definitions
        const val CELL_ID = "chapter-cell"
        const val CELL_DIVISION_ID = "chapter-cell-division"
        const val PERSONS_ID = "chapter-persons"
        const val OBLIGATIONS_ID = "chapter-obligations"

        // Arbitrary creation time of the samples (2026-01-01), one millisecond apart
        private const val SAMPLE_CREATED_AT = 1_767_225_600_000L

        val SAMPLE_CHAPTERS = listOf(
            ChapterModel(
                id = CELL_ID,
                courseId = CourseLocalDataSource.BIOLOGY_ID,
                title = "La cellule",
                position = 1,
                createdAt = SAMPLE_CREATED_AT
            ),
            ChapterModel(
                id = CELL_DIVISION_ID,
                courseId = CourseLocalDataSource.BIOLOGY_ID,
                title = "La division cellulaire",
                position = 2,
                createdAt = SAMPLE_CREATED_AT + 1
            ),
            ChapterModel(
                id = PERSONS_ID,
                courseId = CourseLocalDataSource.LAW_ID,
                title = "Les personnes",
                position = 1,
                createdAt = SAMPLE_CREATED_AT + 2
            ),
            ChapterModel(
                id = OBLIGATIONS_ID,
                courseId = CourseLocalDataSource.LAW_ID,
                title = "Les obligations",
                position = 2,
                createdAt = SAMPLE_CREATED_AT + 3
            )
        )
    }
}
