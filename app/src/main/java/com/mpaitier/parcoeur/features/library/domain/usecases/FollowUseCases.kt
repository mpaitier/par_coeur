package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.FollowedUser
import com.mpaitier.parcoeur.features.library.domain.repositories.FollowRepository
import java.text.Collator
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// false when the user is unknown (no user id)
class FollowUserUseCase(
    private val repository: FollowRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(userId: String, username: String): Boolean {
        if (userId.isBlank()) return false
        repository.addFollow(
            FollowedUser(id = UUID.randomUUID().toString(), userId = userId, username = username, followedAt = clock())
        )
        return true
    }
}

class UnfollowUserUseCase(private val repository: FollowRepository) {
    suspend operator fun invoke(userId: String) = repository.removeFollow(userId)
}

// Called when the page of a followed user is opened: they may have changed their username
class UpdateFollowedUsernameUseCase(private val repository: FollowRepository) {
    suspend operator fun invoke(userId: String, username: String) {
        if (username.isNotBlank()) repository.updateUsername(userId, username)
    }
}

// Sorted by username, as the library lists them
class GetFollowedUsersUseCase(private val repository: FollowRepository) {
    private val collator = Collator.getInstance(Locale.FRENCH)

    operator fun invoke(): Flow<List<FollowedUser>> =
        repository.getFollowedUsers().map { users -> users.sortedWith(compareBy(collator) { it.username }) }
}
