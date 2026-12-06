package com.mpaitier.parcoeur.features.deadline.data.datasources

import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import kotlinx.coroutines.flow.Flow

interface DeadlineDataSource {
    fun observeDeadlines(): Flow<List<DeadlineModel>>

    fun observeDeadlines(courseId: String): Flow<List<DeadlineModel>>

    suspend fun insert(deadline: DeadlineModel)

    // The course of a deadline never changes
    suspend fun update(id: String, title: String, date: String)

    suspend fun delete(id: String)
}
