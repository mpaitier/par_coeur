package com.mpaitier.parcoeur.features.library.data.models

import kotlinx.serialization.Serializable

// Firestore collection "follows": one document per followed user, private to
// the user who follows them
@Serializable
data class FollowModel(val id: String, val userId: String, val username: String = "", val followedAt: Long = 0)
