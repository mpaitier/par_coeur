package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository

class RefreshUserUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshUser()
}
