package com.mpaitier.parcoeur.features.chapter.data.datasources

import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import kotlinx.coroutines.flow.Flow

interface ChapterDataSource {
    fun observeAllChapters(): Flow<List<ChapterModel>>

    fun observeChapters(courseId: String): Flow<List<ChapterModel>>

    fun observeChapter(id: String): Flow<ChapterModel?>

    suspend fun insert(chapter: ChapterModel)

    suspend fun updateTitle(id: String, title: String)

    suspend fun delete(id: String)
}
