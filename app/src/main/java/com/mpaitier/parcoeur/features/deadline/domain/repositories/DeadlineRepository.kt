package com.mpaitier.parcoeur.features.deadline.domain.repositories

import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface DeadlineRepository {
    fun getDeadlines(courseId: String): Flow<List<Deadline>>

    // Deadlines of every course
    fun getAllDeadlines(): Flow<List<Deadline>>

    // Returns the id of the created deadline
    suspend fun addDeadline(
        courseId: String,
        title: String,
        date: LocalDate,
        chapterIds: List<String>,
        reminderDays: List<Int>
    ): String

    // The course of a deadline never changes
    suspend fun updateDeadline(
        id: String,
        title: String,
        date: LocalDate,
        chapterIds: List<String>,
        reminderDays: List<Int>
    )

    // Removes a deleted chapter from the deadlines that list it
    suspend fun removeChapter(chapterId: String)

    suspend fun deleteDeadline(id: String)
}
