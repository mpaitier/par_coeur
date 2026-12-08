package com.mpaitier.parcoeur.features.account.domain.entities

// Why a username was refused
enum class UsernameError {
    TOO_SHORT,
    TOO_LONG,

    // Only letters without accents, digits, "_", "." and "-"
    INVALID_CHARACTERS,

    // Already chosen by another user
    TAKEN,

    // The check needs the server: offline, the username cannot be reserved
    NETWORK,

    // Any other failure of the server
    UNKNOWN
}

class UsernameException(val error: UsernameError, cause: Throwable? = null) : Exception(error.name, cause)
