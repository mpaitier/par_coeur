package com.mpaitier.parcoeur.features.moderation.data.models

import kotlinx.serialization.Serializable

// Firestore collection "reports": created by the user who reports, never
// changed afterwards. Enums are stored as text (their names).
@Serializable
data class ReportModel(
    val id: String,
    val target: String,
    val reason: String,
    val comment: String = "",
    val reportedUserId: String = "",
    val reportedUsername: String = "",
    val itemType: String = "",
    val itemId: String = "",
    val title: String = "",
    val createdAt: Long = 0
)
