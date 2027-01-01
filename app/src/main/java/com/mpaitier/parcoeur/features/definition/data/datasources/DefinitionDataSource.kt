package com.mpaitier.parcoeur.features.definition.data.datasources

import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.coroutines.flow.Flow

interface DefinitionDataSource {
    fun observeAllDefinitions(): Flow<List<DefinitionModel>>

    fun observeDefinitions(chapterId: String): Flow<List<DefinitionModel>>

    fun observeDefinition(id: String): Flow<DefinitionModel?>

    suspend fun insert(definition: DefinitionModel)

    // Replaces the term and the content, and the images unless images is null
    suspend fun updateText(id: String, term: String, content: String, images: List<ImageModel>? = null)

    suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String)

    suspend fun updateLevel(id: String, level: String)

    // Saves the new level and adds the exercise time to the history
    suspend fun recordExercise(id: String, level: String, practicedAt: Long)

    // Back to the first level with an empty history, for all these definitions at once
    suspend fun resetProgress(ids: Set<String>)

    suspend fun delete(id: String)
}
