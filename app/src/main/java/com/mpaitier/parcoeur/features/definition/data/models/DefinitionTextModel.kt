package com.mpaitier.parcoeur.features.definition.data.models

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PRIVATE
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.serialization.Serializable

// What can be shared of a definition (Firestore collection "definitions").
// The learning progress belongs to each user and lives in ProgressModel.
@Serializable
data class DefinitionTextModel(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val isPublic: Boolean = true,
    val visibility: String = VISIBILITY_PRIVATE,
    // Id of the library item it was copied from, empty otherwise
    val sourceId: String = "",
    // Images shown with the content, empty for the definitions created before
    val images: List<ImageModel> = emptyList(),
    // Creation time in epoch milliseconds, 0 for the definitions created before
    val createdAt: Long = 0L
)
