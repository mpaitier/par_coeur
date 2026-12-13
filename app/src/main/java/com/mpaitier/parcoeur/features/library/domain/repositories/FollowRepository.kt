package com.mpaitier.parcoeur.features.library.domain.repositories

import com.mpaitier.parcoeur.features.library.domain.entities.FollowedUser
import kotlinx.coroutines.flow.Flow

// Users followed by the signed-in user, private to them
interface FollowRepository {
    fun getFollowedUsers(): Flow<List<FollowedUser>>

    // Does nothing when this user is already followed
    suspend fun addFollow(user: FollowedUser)

    suspend fun removeFollow(userId: String)

    // Keeps the username of a followed user up to date; nothing when not followed
    suspend fun updateUsername(userId: String, username: String)
}
