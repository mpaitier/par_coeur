package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardSortRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardNeighbors
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetFlashcardNeighborsUseCaseTest {
    private var now = 100L
    private val repository = inMemoryFlashcardRepository { now++ }
    private val sortRepository = FlashcardSortRepositoryImpl(InMemoryListStore())
    private val neighbors = GetFlashcardNeighborsUseCase(repository, sortRepository)

    @Test
    fun `alphabetical order of the chapter by default, nothing past the ends`() = runTest {
        val noyau = repository.addFlashcard("chapter", "Noyau ?", "…")
        val adn = repository.addFlashcard("chapter", "ADN ?", "…")
        val mitose = repository.addFlashcard("chapter", "Mitose ?", "…")
        repository.addFlashcard("other", "Autre chapitre", "…")

        assertEquals(FlashcardNeighbors(null, mitose, 1, 3), neighbors(adn).first())
        assertEquals(FlashcardNeighbors(adn, noyau, 2, 3), neighbors(mitose).first())
        assertEquals(FlashcardNeighbors(mitose, null, 3, 3), neighbors(noyau).first())
    }

    @Test
    fun `follows the order chosen for the chapter`() = runTest {
        val first = repository.addFlashcard("chapter", "B ?", "…")
        val second = repository.addFlashcard("chapter", "A ?", "…")
        SelectFlashcardSortUseCase(sortRepository)(FlashcardSortOrder.CREATION)

        // Most recent first
        assertEquals(FlashcardNeighbors(null, first, 1, 2), neighbors(second).first())
    }

    @Test
    fun `nothing for a flashcard that does not exist`() = runTest {
        assertNull(neighbors("missing").first())
    }
}
