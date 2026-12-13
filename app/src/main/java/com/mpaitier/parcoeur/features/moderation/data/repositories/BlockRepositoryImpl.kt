package com.mpaitier.parcoeur.features.moderation.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.moderation.data.mappers.toEntity
import com.mpaitier.parcoeur.features.moderation.data.mappers.toModel
import com.mpaitier.parcoeur.features.moderation.data.models.BlockModel
import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser
import com.mpaitier.parcoeur.features.moderation.domain.repositories.BlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Reads and writes go through a ListStore: Firestore in the app, memory in tests
class BlockRepositoryImpl(private val store: ListStore<BlockModel>) : BlockRepository {
    override fun getBlockedUsers(): Flow<List<BlockedUser>> = store.items.map { models -> models.map { it.toEntity() } }

    override suspend fun addBlock(user: BlockedUser) {
        store.update { list -> if (list.any { it.userId == user.userId }) list else list + user.toModel() }
    }

    override suspend fun removeBlock(userId: String) {
        store.update { list -> list.filterNot { it.userId == userId } }
    }
}
