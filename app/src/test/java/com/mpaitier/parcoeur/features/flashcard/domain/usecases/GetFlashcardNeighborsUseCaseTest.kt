package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardSortRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardNeighbors
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetFlashcardNeighborsUseCaseTest {
    private var now = 100L
    private val repository = inMemoryFlashcardRepository { now++ }
    private val sortRepository = FlashcardSortRepositoryImpl(InMemoryListStore())
    private val place = GetFlashcardNeighborsUseCase(repository, sortRepository)

    private suspend fun neighbors(id: String) = place(flowOf(id)).first()?.neighbors

    @Test
    fun `alphabetical order of the chapter by default, the ends joined in a loop`() = runTest {
        val noyau = repository.addFlashcard("chapter", "Noyau ?", "…")
        val adn = repository.addFlashcard("chapter", "ADN ?", "…")
        val mitose = repository.addFlashcard("chapter", "Mitose ?", "…")
        repository.addFlashcard("other", "Autre chapitre", "…")

        assertEquals(FlashcardNeighbors(noyau, mitose, 1, 3), neighbors(adn))
        assertEquals(FlashcardNeighbors(adn, noyau, 2, 3), neighbors(mitose))
        assertEquals(FlashcardNeighbors(mitose, adn, 3, 3), neighbors(noyau))
    }

    @Test
    fun `follows the order chosen for the chapter`() = runTest {
        val first = repository.addFlashcard("chapter", "B ?", "…")
        val second = repository.addFlashcard("chapter", "A ?", "…")
        SelectFlashcardSortUseCase(sortRepository)(FlashcardSortOrder.CREATION)

        // Most recent first
        assertEquals(FlashcardNeighbors(first, first, 1, 2), neighbors(second))
    }

    @Test
    fun `a flashcard alone has no neighbor`() = runTest {
        val alone = repository.addFlashcard("chapter", "Seule ?", "…")

        assertEquals(FlashcardNeighbors(null, null, 1, 1), neighbors(alone))
    }

    @Test
    fun `nothing for a flashcard that does not exist`() = runTest {
        assertNull(place(flowOf("missing")).first())
    }
}
