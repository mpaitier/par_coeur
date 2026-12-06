package com.mpaitier.parcoeur.features.definition.data.models

// The level is stored as text (the enum name), as it will be in Firestore
data class DefinitionModel(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: String
)
