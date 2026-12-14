package com.mpaitier.parcoeur.features.definition.data.repositories

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DefinitionRepositoryImplTest {
    private var now = 1_000L
    private val repository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore())) { now }

    @Test
    fun `a new definition records its creation time`() = runTest {
        val id = repository.addDefinition("c", "Atome", "…")

        assertEquals(1_000L, repository.getDefinition(id).first()?.createdAt)
    }

    @Test
    fun `definitions added within the same millisecond keep their order`() = runTest {
        val first = repository.addDefinition("c", "Noyau", "…")
        val second = repository.addDefinition("c", "Atome", "…")
        val third = repository.addDefinition("c", "Électron", "…")

        val createdAt = repository.getAllDefinitions().first().associate { it.id to it.createdAt }
        assertEquals(listOf(1_000L, 1_001L, 1_002L), listOf(first, second, third).map { createdAt.getValue(it) })
    }

    @Test
    fun `a later clock is used as it is`() = runTest {
        repository.addDefinition("c", "Noyau", "…")
        now = 5_000L
        val id = repository.addDefinition("c", "Atome", "…")

        assertEquals(5_000L, repository.getDefinition(id).first()?.createdAt)
    }
}
