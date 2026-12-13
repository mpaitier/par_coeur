package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.library.data.repositories.FollowRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FollowUseCasesTest {
    private val repository = FollowRepositoryImpl(InMemoryListStore())
    private val follow = FollowUserUseCase(repository, clock = { 42L })
    private val followedUsers = GetFollowedUsersUseCase(repository)

    @Test
    fun `a user is followed once, even when followed twice`() = runTest {
        assertTrue(follow("user-frakas", "Frakas"))
        assertTrue(follow("user-frakas", "Frakas"))

        val followed = followedUsers().first().single()
        assertEquals("user-frakas", followed.userId)
        assertEquals(42L, followed.followedAt)
    }

    @Test
    fun `a user without id cannot be followed`() = runTest {
        assertFalse(follow("", "Frakas"))
        assertTrue(followedUsers().first().isEmpty())
    }

    @Test
    fun `followed users are sorted by username and can be unfollowed`() = runTest {
        follow("user-zoe", "Zoé")
        follow("user-anna", "anna")
        follow("user-eli", "Éli")

        assertEquals(listOf("anna", "Éli", "Zoé"), followedUsers().first().map { it.username })

        UnfollowUserUseCase(repository)("user-eli")
        assertEquals(listOf("anna", "Zoé"), followedUsers().first().map { it.username })
    }

    @Test
    fun `the username of a followed user follows their changes, and nothing else is added`() = runTest {
        follow("user-frakas", "Frakas")
        val update = UpdateFollowedUsernameUseCase(repository)

        update("user-frakas", "Frakas2")
        update("user-other", "Other")
        update("user-frakas", " ")

        assertEquals(listOf("Frakas2"), followedUsers().first().map { it.username })
    }
}
