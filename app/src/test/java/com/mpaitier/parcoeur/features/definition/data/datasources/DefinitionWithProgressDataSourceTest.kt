package com.mpaitier.parcoeur.features.definition.data.datasources

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionTextModel
import com.mpaitier.parcoeur.features.definition.data.models.ProgressModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefinitionWithProgressDataSourceTest {
    private val texts = InMemoryListStore<DefinitionTextModel>()
    private val progress = InMemoryListStore<ProgressModel>()
    private val dataSource = DefinitionWithProgressDataSource(texts, progress)

    private fun newDefinition(id: String = "d1") = DefinitionModel(
        id = id,
        chapterId = "c1",
        term = "Mitose",
        content = "Division cellulaire",
        level = ProgressModel.NOT_STARTED
    )

    @Test
    fun `a new definition has no progress document`() = runTest {
        dataSource.insert(newDefinition())

        assertEquals(listOf(DefinitionTextModel("d1", "c1", "Mitose", "Division cellulaire")), texts.items.value)
        assertTrue(progress.items.value.isEmpty())
        assertEquals(newDefinition(), dataSource.observeDefinition("d1").first())
    }

    @Test
    fun `an exercise creates the progress, then adds to it`() = runTest {
        dataSource.insert(newDefinition())

        dataSource.recordExercise("d1", "LEVEL_1_FEW_BLANKS", practicedAt = 10L)
        dataSource.recordExercise("d1", "LEVEL_1_MANY_BLANKS", practicedAt = 20L)

        val definition = dataSource.observeDefinition("d1").first()
        assertEquals("LEVEL_1_MANY_BLANKS", definition?.level)
        assertEquals(listOf(10L, 20L), definition?.practiceDates)
        assertEquals(1, progress.items.value.size)
    }

    @Test
    fun `editing the text keeps the progress`() = runTest {
        dataSource.insert(newDefinition())
        dataSource.updateLevel("d1", "LEVEL_3_FEW_BLANKS")

        dataSource.updateText("d1", "Méiose", "Deux divisions")

        val definition = dataSource.observeDefinition("d1").first()
        assertEquals("Méiose", definition?.term)
        assertEquals("LEVEL_3_FEW_BLANKS", definition?.level)
    }

    @Test
    fun `deleting a definition deletes its progress`() = runTest {
        dataSource.insert(newDefinition())
        dataSource.updateLevel("d1", "LEVEL_4")

        dataSource.delete("d1")

        assertNull(dataSource.observeDefinition("d1").first())
        assertTrue(progress.items.value.isEmpty())
    }

    @Test
    fun `resetting removes the progress and keeps the text`() = runTest {
        dataSource.insert(newDefinition("d1"))
        dataSource.insert(newDefinition("d2"))
        dataSource.recordExercise("d1", "LEVEL_4", practicedAt = 10L)
        dataSource.recordExercise("d2", "LEVEL_4", practicedAt = 20L)

        dataSource.resetProgress(setOf("d1"))

        assertEquals(newDefinition("d1"), dataSource.observeDefinition("d1").first())
        assertEquals(listOf("d2"), progress.items.value.map { it.definitionId })
    }

    @Test
    fun `definitions are filtered by chapter`() = runTest {
        dataSource.insert(newDefinition("d1"))
        dataSource.insert(newDefinition("d2").copy(chapterId = "c2"))

        assertEquals(listOf("d2"), dataSource.observeDefinitions("c2").first().map { it.id })
    }

    @Test
    fun `the creation time is kept with the text`() = runTest {
        dataSource.insert(newDefinition().copy(createdAt = 42L))
        dataSource.updateText("d1", term = "Mitose", content = "Division en deux", images = null)

        assertEquals(42L, texts.items.value.single().createdAt)
        assertEquals(42L, dataSource.observeDefinition("d1").first()?.createdAt)
    }
}
