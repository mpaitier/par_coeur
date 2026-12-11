package com.mpaitier.parcoeur.features.flashcard.data.models

import kotlinx.serialization.Serializable

// The order is stored as text (the enum name)
@Serializable
data class FlashcardSortModel(val order: String = "QUESTION", val ascending: Boolean = true)
