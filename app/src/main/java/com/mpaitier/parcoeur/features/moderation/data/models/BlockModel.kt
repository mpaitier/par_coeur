package com.mpaitier.parcoeur.features.moderation.data.models

import kotlinx.serialization.Serializable

// Firestore collection "blocks": one document per blocked author, private to
// the user who blocked them
@Serializable
data class BlockModel(val id: String, val userId: String, val username: String = "", val blockedAt: Long = 0)
