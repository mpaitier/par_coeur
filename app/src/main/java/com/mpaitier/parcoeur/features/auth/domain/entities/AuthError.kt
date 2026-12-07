package com.mpaitier.parcoeur.features.auth.domain.entities

// Errors the screens know how to explain. The data layer translates the
// errors of the auth provider into these values.
enum class AuthError {
    // Wrong email or password, or no account for this email: the provider
    // does not tell them apart, on purpose
    INVALID_CREDENTIALS,
    INVALID_EMAIL,
    EMAIL_ALREADY_USED,
    WEAK_PASSWORD,
    TOO_MANY_REQUESTS,
    NETWORK,
    UNKNOWN
}

// Carried by the failures of the Result returned by the repository
class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(error.name, cause)
