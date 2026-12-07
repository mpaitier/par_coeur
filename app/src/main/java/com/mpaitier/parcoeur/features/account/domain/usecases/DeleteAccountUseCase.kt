package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.repositories.UserDataRepository
import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository

// Proves the identity again, deletes the data, then the account.
// Each step stops the next one when it fails: the data is never deleted
// with a wrong password, and the account is never deleted with its data left.
class DeleteAccountUseCase(
    private val authRepository: AuthRepository,
    private val userDataRepository: UserDataRepository
) {
    suspend operator fun invoke(reauthentication: Reauthentication): Result<Unit> {
        authRepository.reauthenticate(reauthentication).onFailure { return Result.failure(it) }
        userDataRepository.deleteAllData().onFailure { return Result.failure(it) }
        return authRepository.deleteAccount()
    }
}
