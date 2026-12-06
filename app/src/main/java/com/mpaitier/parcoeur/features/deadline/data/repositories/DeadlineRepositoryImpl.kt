package com.mpaitier.parcoeur.features.deadline.data.repositories

import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineDataSource
import com.mpaitier.parcoeur.features.deadline.data.mappers.toEntity
import com.mpaitier.parcoeur.features.deadline.data.mappers.toModel
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DeadlineRepositoryImpl(private val dataSource: DeadlineDataSource) : DeadlineRepository {
    override fun getDeadlines(courseId: String): Flow<List<Deadline>> =
        dataSource.observeDeadlines(courseId).map { models -> models.map { it.toEntity() } }

    override fun getAllDeadlines(): Flow<List<Deadline>> =
        dataSource.observeDeadlines().map { models -> models.map { it.toEntity() } }

    override suspend fun addDeadline(courseId: String, title: String, date: LocalDate): String {
        val id = UUID.randomUUID().toString()
        dataSource.insert(Deadline(id = id, courseId = courseId, title = title, date = date).toModel())
        return id
    }

    override suspend fun updateDeadline(id: String, title: String, date: LocalDate) {
        dataSource.update(id = id, title = title, date = date.toString())
    }

    override suspend fun deleteDeadline(id: String) {
        dataSource.delete(id)
    }
}
