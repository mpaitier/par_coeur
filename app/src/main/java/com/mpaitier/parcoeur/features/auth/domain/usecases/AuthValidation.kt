package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException

// Same minimum as Firebase: checking it here avoids a network call for nothing
const val MIN_PASSWORD_LENGTH = 6

// Light check only, the provider has the final word on the format
internal fun isEmailFormatValid(email: String): Boolean {
    val at = email.indexOf('@')
    return at > 0 && at == email.lastIndexOf('@') && email.indexOf('.', startIndex = at) > at + 1 &&
        !email.endsWith('.') && email.none { it.isWhitespace() }
}

internal fun <T> authFailure(error: AuthError): Result<T> = Result.failure(AuthException(error))
