package com.mpaitier.parcoeur.features.deadline.data.datasources

import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import kotlinx.coroutines.flow.Flow

interface DeadlineDataSource {
    fun observeDeadlines(): Flow<List<DeadlineModel>>

    fun observeDeadlines(courseId: String): Flow<List<DeadlineModel>>

    suspend fun insert(deadline: DeadlineModel)

    // Replaces every deadline matching predicate by the result of transform
    suspend fun update(predicate: (DeadlineModel) -> Boolean, transform: (DeadlineModel) -> DeadlineModel)

    suspend fun delete(id: String)
}
