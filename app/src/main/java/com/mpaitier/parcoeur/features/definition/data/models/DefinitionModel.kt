package com.mpaitier.parcoeur.features.definition.data.models

import kotlinx.serialization.Serializable

// The level is stored as text (the enum name), as it will be in Firestore
@Serializable
data class DefinitionModel(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: String,
    val practiceDates: List<Long> = emptyList()
)
