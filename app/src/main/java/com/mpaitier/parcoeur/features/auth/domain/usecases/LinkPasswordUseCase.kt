package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository

// Lets an account created with Google also sign in with its email and a password
class LinkPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(password: String): Result<Unit> {
        if (password.length < MIN_PASSWORD_LENGTH) return authFailure(AuthError.WEAK_PASSWORD)
        return repository.linkPassword(password)
    }
}
