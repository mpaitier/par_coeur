package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository

class SignUpWithEmailUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()
        return when {
            !isEmailFormatValid(trimmedEmail) -> authFailure(AuthError.INVALID_EMAIL)
            password.length < MIN_PASSWORD_LENGTH -> authFailure(AuthError.WEAK_PASSWORD)
            else -> repository.signUpWithEmail(trimmedEmail, password)
        }
    }
}
