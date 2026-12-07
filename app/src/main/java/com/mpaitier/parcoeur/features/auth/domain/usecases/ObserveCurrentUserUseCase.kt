package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<User?> = repository.currentUser
}
