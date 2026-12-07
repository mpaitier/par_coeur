package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository

class SendPasswordResetUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): Result<Unit> {
        val trimmedEmail = email.trim()
        if (!isEmailFormatValid(trimmedEmail)) return authFailure(AuthError.INVALID_EMAIL)
        return repository.sendPasswordReset(trimmedEmail)
    }
}
