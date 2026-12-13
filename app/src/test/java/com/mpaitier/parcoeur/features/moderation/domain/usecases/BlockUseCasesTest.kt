package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.library.data.repositories.FollowRepositoryImpl
import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.usecases.ArrangeLibraryResultsUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.FollowUserUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.GetFollowedUsersUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.libraryKeywords
import com.mpaitier.parcoeur.features.moderation.data.repositories.BlockRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockUseCasesTest {
    private val repository = BlockRepositoryImpl(InMemoryListStore())
    private val follows = FollowRepositoryImpl(InMemoryListStore())
    private val block = BlockAuthorUseCase(repository, follows, clock = { 42L })
    private val blockedUsers = GetBlockedUsersUseCase(repository)

    @Test
    fun `an author is blocked once, even when blocked twice`() = runTest {
        assertTrue(block("user-frakas", "Frakas"))
        assertTrue(block("user-frakas", "Frakas"))

        val blocked = blockedUsers().first().single()
        assertEquals("user-frakas", blocked.userId)
        assertEquals("Frakas", blocked.username)
        assertEquals(42L, blocked.blockedAt)
    }

    @Test
    fun `blocking a followed author stops following them`() = runTest {
        FollowUserUseCase(follows)("user-frakas", "Frakas")

        block("user-frakas", "Frakas")

        assertTrue(GetFollowedUsersUseCase(follows)().first().isEmpty())
    }

    @Test
    fun `an author without user id cannot be blocked`() = runTest {
        assertFalse(block("", "Frakas"))
        assertTrue(blockedUsers().first().isEmpty())
    }

    @Test
    fun `blocked authors are sorted by username and can be unblocked`() = runTest {
        block("user-zoe", "zoé")
        block("user-anna", "Anna")
        block("user-max", "max")

        assertEquals(listOf("Anna", "max", "zoé"), blockedUsers().first().map { it.username })

        UnblockAuthorUseCase(repository)("user-max")
        assertEquals(listOf("Anna", "zoé"), blockedUsers().first().map { it.username })
    }

    @Test
    fun `the items of a blocked author leave the library results`() {
        val entries = listOf(
            libraryEntry(title = "Mitose", ownerId = "user-frakas"),
            libraryEntry(title = "Méiose", ownerId = "user-anna")
        )

        val results = ArrangeLibraryResultsUseCase()(
            entries = entries,
            query = "biologie",
            added = AddedSources(),
            onlyNotAdded = false,
            blockedUserIds = setOf("user-frakas")
        )

        assertEquals(listOf("Méiose"), (results.direct + results.related).map { it.entry.title })
    }

    private fun libraryEntry(title: String, ownerId: String) = LibraryEntry(
        id = "DEFINITION-$title",
        type = LibraryItemType.DEFINITION,
        itemId = title,
        title = title,
        courseName = "Biologie",
        ownerId = ownerId,
        keywords = libraryKeywords(listOf(title, "Biologie"))
    )
}
