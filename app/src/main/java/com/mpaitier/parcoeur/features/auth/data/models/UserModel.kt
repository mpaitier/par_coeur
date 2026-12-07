package com.mpaitier.parcoeur.features.auth.data.models

// Shape of a user as the auth provider describes it.
// providerIds holds the provider ids of Firebase ("password", "google.com"...).
data class UserModel(val id: String, val email: String?, val isEmailVerified: Boolean, val providerIds: List<String>)
