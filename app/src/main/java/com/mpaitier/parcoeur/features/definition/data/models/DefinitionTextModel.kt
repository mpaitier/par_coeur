package com.mpaitier.parcoeur.features.definition.data.models

import kotlinx.serialization.Serializable

// What can be shared of a definition (Firestore collection "definitions").
// The learning progress belongs to each user and lives in ProgressModel.
@Serializable
data class DefinitionTextModel(val id: String, val chapterId: String, val term: String, val content: String)
