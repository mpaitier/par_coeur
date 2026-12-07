package com.mpaitier.parcoeur.features.chapter.domain.repositories

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import kotlinx.coroutines.flow.Flow

interface ChapterRepository {
    // Chapters of every course
    fun getAllChapters(): Flow<List<Chapter>>

    // Chapters of a course, sorted by position
    fun getChapters(courseId: String): Flow<List<Chapter>>

    fun getChapter(id: String): Flow<Chapter?>

    // Returns the id of the created chapter
    suspend fun addChapter(courseId: String, title: String, position: Int): String

    suspend fun renameChapter(id: String, title: String)

    // Gives each chapter of the list the position matching its index, starting at 1
    suspend fun reorderChapters(orderedIds: List<String>)

    // Replaces the teachers of the chapter
    suspend fun setTeachers(id: String, teacherIds: List<String>)

    suspend fun deleteChapter(id: String)
}
