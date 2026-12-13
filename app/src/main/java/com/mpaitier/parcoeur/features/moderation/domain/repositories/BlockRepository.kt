package com.mpaitier.parcoeur.features.moderation.domain.repositories

import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser
import kotlinx.coroutines.flow.Flow

// Authors blocked by the signed-in user, private to them
interface BlockRepository {
    fun getBlockedUsers(): Flow<List<BlockedUser>>

    // Does nothing when this user is already blocked
    suspend fun addBlock(user: BlockedUser)

    suspend fun removeBlock(userId: String)
}
