package com.mpaitier.parcoeur.features.year.data.models

import kotlinx.serialization.Serializable

// Firestore collection "years", private to its owner. Enums are stored as text.
@Serializable
data class YearModel(
    val id: String,
    val level: String,
    val naming: String = "DEGREE",
    val color: Int,
    val periodType: String = "SEMESTER",
    val createdAt: Long = 0L
)
