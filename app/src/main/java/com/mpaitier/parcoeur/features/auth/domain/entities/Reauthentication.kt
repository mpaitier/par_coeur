package com.mpaitier.parcoeur.features.auth.domain.entities

// Proof asked again before a sensitive action (deleting the account):
// Firebase refuses it when the last sign in is too old
sealed interface Reauthentication {
    data class Password(val password: String) : Reauthentication

    data class Google(val idToken: String) : Reauthentication
}
