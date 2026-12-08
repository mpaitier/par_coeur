package com.mpaitier.parcoeur.features.account.data.models

import kotlinx.serialization.Serializable

// Firestore document users/{userId}. username is written only with its
// reservation in usernames/{username}, in the same transaction.
@Serializable
data class ProfileModel(val username: String = "", val school: String = "", val promo: String = "") {
    companion object {
        const val USERNAME_FIELD = "username"
    }
}
