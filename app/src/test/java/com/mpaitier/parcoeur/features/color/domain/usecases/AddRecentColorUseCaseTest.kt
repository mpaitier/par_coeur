package com.mpaitier.parcoeur.features.color.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.color.data.repositories.RecentColorRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AddRecentColorUseCaseTest {
    private val repository = RecentColorRepositoryImpl(InMemoryListStore())
    private val addRecentColor = AddRecentColorUseCase(repository)
    private val getRecentColors = GetRecentColorsUseCase(repository)

    @Test
    fun `newest color comes first`() = runTest {
        addRecentColor(1)
        addRecentColor(2)

        assertEquals(listOf(2, 1), getRecentColors().first())
    }

    @Test
    fun `reused color moves to the front without duplicate`() = runTest {
        addRecentColor(1)
        addRecentColor(2)
        addRecentColor(1)

        assertEquals(listOf(1, 2), getRecentColors().first())
    }

    @Test
    fun `only the 12 most recent colors are kept`() = runTest {
        (1..15).forEach { addRecentColor(it) }

        assertEquals((15 downTo 4).toList(), getRecentColors().first())
    }
}
