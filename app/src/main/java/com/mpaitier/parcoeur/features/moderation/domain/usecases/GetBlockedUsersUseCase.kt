package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser
import com.mpaitier.parcoeur.features.moderation.domain.repositories.BlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Sorted by username, as the settings list them
class GetBlockedUsersUseCase(private val repository: BlockRepository) {
    operator fun invoke(): Flow<List<BlockedUser>> =
        repository.getBlockedUsers().map { users -> users.sortedBy { it.username.lowercase() } }
}
