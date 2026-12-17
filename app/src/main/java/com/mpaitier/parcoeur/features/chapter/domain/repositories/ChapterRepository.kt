package com.mpaitier.parcoeur.features.chapter.domain.repositories

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import kotlinx.coroutines.flow.Flow

interface ChapterRepository {
    // Chapters of every course
    fun getAllChapters(): Flow<List<Chapter>>

    // Chapters of a course, sorted by position
    fun getChapters(courseId: String): Flow<List<Chapter>>

    fun getChapter(id: String): Flow<Chapter?>

    // Returns the id of the created chapter, public unless made private later;
    // isShared tells whether its course is in the library; sourceId is the
    // library item it is copied from, if any; teacherIds are its teachers,
    // chosen among those of the course
    suspend fun addChapter(
        courseId: String,
        title: String,
        position: Int,
        isShared: Boolean = false,
        sourceId: String = "",
        teacherIds: List<String> = emptyList()
    ): String

    suspend fun renameChapter(id: String, title: String)

    // Gives each chapter of the list the position matching its index, starting at 1
    suspend fun reorderChapters(orderedIds: List<String>)

    // Replaces the teachers of the chapter
    suspend fun setTeachers(id: String, teacherIds: List<String>)

    suspend fun setVisibility(id: String, isPublic: Boolean, isShared: Boolean)

    suspend fun deleteChapter(id: String)
}
