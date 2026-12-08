package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.UsernameError

const val USERNAME_MIN_LENGTH = 3
const val USERNAME_MAX_LENGTH = 20

// The same pattern is checked by the Firestore rules (match /usernames)
private val allowedCharacters = Regex("[A-Za-z0-9_.-]+")

// null when the username can be asked to the server. The case is kept:
// "Mathias" and "mathias" are two different usernames.
fun validateUsername(username: String): UsernameError? = when {
    username.length < USERNAME_MIN_LENGTH -> UsernameError.TOO_SHORT
    username.length > USERNAME_MAX_LENGTH -> UsernameError.TOO_LONG
    !allowedCharacters.matches(username) -> UsernameError.INVALID_CHARACTERS
    else -> null
}
