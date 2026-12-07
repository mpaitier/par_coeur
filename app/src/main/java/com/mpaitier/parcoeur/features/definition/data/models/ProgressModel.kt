package com.mpaitier.parcoeur.features.definition.data.models

import kotlinx.serialization.Serializable

// Learning progress of the user on one definition (Firestore collection "progress").
// No document until the first change: a definition without progress is NOT_STARTED.
@Serializable
data class ProgressModel(
    val definitionId: String,
    val level: String = NOT_STARTED,
    val practiceDates: List<Long> = emptyList()
) {
    companion object {
        const val NOT_STARTED = "NOT_STARTED"
    }
}
