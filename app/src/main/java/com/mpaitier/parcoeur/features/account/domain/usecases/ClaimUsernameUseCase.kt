package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.UsernameException
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository

// Reserves a username for the signed-in user and frees their previous one.
// Fails with a UsernameException when it is invalid, taken or when offline.
class ClaimUsernameUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(username: String): Result<Unit> {
        val trimmed = username.trim()
        validateUsername(trimmed)?.let { return Result.failure(UsernameException(it)) }
        return repository.claimUsername(trimmed)
    }
}
