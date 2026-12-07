package com.mpaitier.parcoeur.features.account.data.models

import kotlinx.serialization.Serializable

// Firestore document users/{userId}
@Serializable
data class ProfileModel(val school: String = "", val promo: String = "")
