package com.mpaitier.parcoeur.features.definition.domain.repositories

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlinx.coroutines.flow.Flow

interface DefinitionRepository {
    // Definitions of every chapter
    fun getAllDefinitions(): Flow<List<Definition>>

    fun getDefinitions(chapterId: String): Flow<List<Definition>>

    fun getDefinition(id: String): Flow<Definition?>

    // Returns the id of the created definition, which starts at LearningLevel.NOT_STARTED
    suspend fun addDefinition(chapterId: String, term: String, content: String): String

    suspend fun updateDefinition(id: String, term: String, content: String)

    suspend fun updateLevel(id: String, level: LearningLevel)

    // Result of an exercise: new level, and the exercise time added to the history
    suspend fun recordExercise(id: String, level: LearningLevel, practicedAt: Long)

    suspend fun deleteDefinition(id: String)
}
