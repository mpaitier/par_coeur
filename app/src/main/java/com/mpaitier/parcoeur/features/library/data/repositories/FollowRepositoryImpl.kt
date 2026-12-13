package com.mpaitier.parcoeur.features.library.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.library.data.mappers.toEntity
import com.mpaitier.parcoeur.features.library.data.mappers.toModel
import com.mpaitier.parcoeur.features.library.data.models.FollowModel
import com.mpaitier.parcoeur.features.library.domain.entities.FollowedUser
import com.mpaitier.parcoeur.features.library.domain.repositories.FollowRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Reads and writes go through a ListStore: Firestore in the app, memory in tests
class FollowRepositoryImpl(private val store: ListStore<FollowModel>) : FollowRepository {
    override fun getFollowedUsers(): Flow<List<FollowedUser>> =
        store.items.map { models -> models.map { it.toEntity() } }

    override suspend fun addFollow(user: FollowedUser) {
        store.update { list -> if (list.any { it.userId == user.userId }) list else list + user.toModel() }
    }

    override suspend fun removeFollow(userId: String) {
        store.update { list -> list.filterNot { it.userId == userId } }
    }

    // Only the changed document is written: FirestoreListStore compares the items
    override suspend fun updateUsername(userId: String, username: String) {
        store.update { list -> list.map { if (it.userId == userId) it.copy(username = username) else it } }
    }
}
