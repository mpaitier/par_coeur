package com.mpaitier.parcoeur.features.chapter.data.repositories

import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterDataSource
import com.mpaitier.parcoeur.features.chapter.data.mappers.toEntity
import com.mpaitier.parcoeur.features.chapter.data.mappers.toModel
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// clock gives the current time in epoch milliseconds; tests replace it to control creation dates
class ChapterRepositoryImpl(
    private val dataSource: ChapterDataSource,
    private val clock: () -> Long = System::currentTimeMillis
) : ChapterRepository {
    override fun getAllChapters(): Flow<List<Chapter>> =
        dataSource.observeAllChapters().map { models -> models.map { it.toEntity() } }

    override fun getChapters(courseId: String): Flow<List<Chapter>> =
        dataSource.observeChapters(courseId).map { models ->
            models.map { it.toEntity() }.sortedBy { it.position }
        }

    override fun getChapter(id: String): Flow<Chapter?> = dataSource.observeChapter(id).map { it?.toEntity() }

    override suspend fun addChapter(
        courseId: String,
        title: String,
        position: Int,
        isShared: Boolean,
        sourceId: String,
        teacherIds: List<String>
    ): String {
        val id = UUID.randomUUID().toString()
        dataSource.insert(
            Chapter(
                id = id,
                courseId = courseId,
                title = title,
                position = position,
                createdAt = clock(),
                teacherIds = teacherIds,
                isShared = isShared,
                sourceId = sourceId
            ).toModel()
        )
        return id
    }

    override suspend fun renameChapter(id: String, title: String) {
        dataSource.updateTitle(id, title)
    }

    override suspend fun reorderChapters(orderedIds: List<String>) {
        dataSource.updatePositions(orderedIds.withIndex().associate { (index, id) -> id to index + 1 })
    }

    override suspend fun setTeachers(id: String, teacherIds: List<String>) {
        dataSource.updateTeachers(id, teacherIds)
    }

    override suspend fun setVisibility(id: String, isPublic: Boolean, isShared: Boolean) {
        dataSource.updateVisibility(id, isPublic, visibilityOf(isShared))
    }

    override suspend fun deleteChapter(id: String) {
        dataSource.delete(id)
    }
}
