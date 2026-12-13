package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.FakeLibraryRepository
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchAuthorsUseCaseTest {
    private fun entry(title: String, author: String, ownerId: String) = LibraryEntry(
        id = "COURSE-$title",
        type = LibraryItemType.COURSE,
        itemId = title,
        title = title,
        author = author,
        school = "ISEN",
        ownerId = ownerId,
        keywords = libraryKeywords(listOf(title, author))
    )

    private val search = SearchAuthorsUseCase(
        FakeLibraryRepository(
            entries = listOf(
                entry("Biologie", "Frakas", "user-frakas"),
                entry("Chimie", "Frakas", "user-frakas"),
                entry("Électronique", "Franck", "user-franck"),
                // Found by its title, not by its author
                entry("Fractions", "Anna", "user-anna")
            )
        )
    )

    @Test
    fun `a user is found once by the start of their username, case and accents aside`() = runTest {
        val authors = search("FRA").getOrThrow()

        assertEquals(listOf("Frakas", "Franck"), authors.map { it.username })
        assertEquals(listOf("user-frakas", "user-franck"), authors.map { it.ownerId })
        assertEquals("ISEN", authors.first().school)
    }

    @Test
    fun `an empty query finds nobody`() = runTest {
        assertTrue(search("  ").getOrThrow().isEmpty())
    }
}
