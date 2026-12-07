package com.mpaitier.parcoeur.features.auth.domain.entities

// The signed-in user. The id is the one used to store their data.
data class User(val id: String, val email: String?, val isEmailVerified: Boolean, val providers: Set<AuthProvider>) {
    // An account created with Google can add a password later
    val hasPassword: Boolean get() = AuthProvider.PASSWORD in providers
}
