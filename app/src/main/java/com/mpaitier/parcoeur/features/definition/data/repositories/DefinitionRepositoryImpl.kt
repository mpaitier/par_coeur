package com.mpaitier.parcoeur.features.definition.data.repositories

import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionDataSource
import com.mpaitier.parcoeur.features.definition.data.mappers.toEntity
import com.mpaitier.parcoeur.features.definition.data.mappers.toModel
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefinitionRepositoryImpl(private val dataSource: DefinitionDataSource) : DefinitionRepository {
    override fun getAllDefinitions(): Flow<List<Definition>> =
        dataSource.observeAllDefinitions().map { models -> models.map { it.toEntity() } }

    override fun getDefinitions(chapterId: String): Flow<List<Definition>> =
        dataSource.observeDefinitions(chapterId).map { models -> models.map { it.toEntity() } }

    override fun getDefinition(id: String): Flow<Definition?> = dataSource.observeDefinition(id).map { it?.toEntity() }

    override suspend fun addDefinition(
        chapterId: String,
        term: String,
        content: String,
        isShared: Boolean,
        sourceId: String
    ): String {
        val id = UUID.randomUUID().toString()
        val definition = Definition(
            id = id,
            chapterId = chapterId,
            term = term,
            content = content,
            level = LearningLevel.NOT_STARTED,
            isShared = isShared,
            sourceId = sourceId
        )
        dataSource.insert(definition.toModel())
        return id
    }

    override suspend fun updateDefinition(id: String, term: String, content: String) {
        dataSource.updateText(id = id, term = term, content = content)
    }

    override suspend fun setVisibility(id: String, isPublic: Boolean, isShared: Boolean) {
        dataSource.updateVisibility(id = id, isPublic = isPublic, visibility = visibilityOf(isShared))
    }

    override suspend fun updateLevel(id: String, level: LearningLevel) {
        dataSource.updateLevel(id = id, level = level.name)
    }

    override suspend fun recordExercise(id: String, level: LearningLevel, practicedAt: Long) {
        dataSource.recordExercise(id = id, level = level.name, practicedAt = practicedAt)
    }

    override suspend fun deleteDefinition(id: String) {
        dataSource.delete(id)
    }
}
