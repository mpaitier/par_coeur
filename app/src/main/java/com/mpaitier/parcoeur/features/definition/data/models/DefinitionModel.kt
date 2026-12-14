package com.mpaitier.parcoeur.features.definition.data.models

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PRIVATE
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.serialization.Serializable

// The level is stored as text (the enum name), as it will be in Firestore
@Serializable
data class DefinitionModel(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: String,
    val practiceDates: List<Long> = emptyList(),
    val isPublic: Boolean = true,
    val visibility: String = VISIBILITY_PRIVATE,
    val sourceId: String = "",
    // Images shown with the content, empty for the definitions created before
    val images: List<ImageModel> = emptyList(),
    // Creation time in epoch milliseconds, 0 for the definitions created before
    val createdAt: Long = 0L
)
