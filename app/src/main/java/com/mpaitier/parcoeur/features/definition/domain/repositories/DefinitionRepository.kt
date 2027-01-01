package com.mpaitier.parcoeur.features.definition.domain.repositories

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlinx.coroutines.flow.Flow

interface DefinitionRepository {
    // Definitions of every chapter
    fun getAllDefinitions(): Flow<List<Definition>>

    fun getDefinitions(chapterId: String): Flow<List<Definition>>

    fun getDefinition(id: String): Flow<Definition?>

    // Returns the id of the created definition, which starts at LearningLevel.NOT_STARTED.
    // It is public unless made private later; isShared tells whether its chapter is in the library.
    // sourceId is the library item it is copied from, if any. images are already stored.
    suspend fun addDefinition(
        chapterId: String,
        term: String,
        content: String,
        isShared: Boolean = false,
        sourceId: String = "",
        images: List<ElementImage> = emptyList()
    ): String

    // images replaces the images, null keeps them
    suspend fun updateDefinition(id: String, term: String, content: String, images: List<ElementImage>? = null)

    suspend fun setVisibility(id: String, isPublic: Boolean, isShared: Boolean)

    suspend fun updateLevel(id: String, level: LearningLevel)

    // Result of an exercise: new level, and the exercise time added to the history
    suspend fun recordExercise(id: String, level: LearningLevel, practicedAt: Long)

    // Back to LearningLevel.NOT_STARTED with an empty history, for all these definitions at once
    suspend fun resetProgress(ids: Set<String>)

    suspend fun deleteDefinition(id: String)
}
