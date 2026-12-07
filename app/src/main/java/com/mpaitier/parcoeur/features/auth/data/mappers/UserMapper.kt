package com.mpaitier.parcoeur.features.auth.data.mappers

import com.mpaitier.parcoeur.features.auth.data.models.UserModel
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthProvider
import com.mpaitier.parcoeur.features.auth.domain.entities.User

// Same values as EmailAuthProvider.PROVIDER_ID and GoogleAuthProvider.PROVIDER_ID,
// written here so the mapper stays testable without Firebase
private const val PASSWORD_PROVIDER_ID = "password"
private const val GOOGLE_PROVIDER_ID = "google.com"

fun UserModel.toEntity(): User = User(
    id = id,
    email = email,
    isEmailVerified = isEmailVerified,
    providers = providerIds.mapNotNull { providerId ->
        when (providerId) {
            PASSWORD_PROVIDER_ID -> AuthProvider.PASSWORD

            GOOGLE_PROVIDER_ID -> AuthProvider.GOOGLE

            // "firebase" (the account itself) and providers the app does not use
            else -> null
        }
    }.toSet()
)
