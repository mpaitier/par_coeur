package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser
import com.mpaitier.parcoeur.features.moderation.domain.repositories.BlockRepository
import java.util.UUID

// false when the author is unknown (no user id)
class BlockAuthorUseCase(
    private val repository: BlockRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(userId: String, username: String): Boolean {
        if (userId.isBlank()) return false
        repository.addBlock(
            BlockedUser(id = UUID.randomUUID().toString(), userId = userId, username = username, blockedAt = clock())
        )
        return true
    }
}
