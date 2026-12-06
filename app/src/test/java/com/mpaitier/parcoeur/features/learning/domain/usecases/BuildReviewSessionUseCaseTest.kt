package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionFakeDataSource
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildReviewSessionUseCaseTest {
    private val levels = listOf("LEARNED", "NEW", "FAMILIAR", "LEARNING", "NEW", "LEARNED", "FAMILIAR")
    private val dataSource = DefinitionFakeDataSource(
        initialDefinitions = levels.mapIndexed { index, level ->
            DefinitionModel(id = "$index", chapterId = "chapter", term = "T$index", content = "C", level = level)
        }
    )
    private val buildSession = BuildReviewSessionUseCase(DefinitionRepositoryImpl(dataSource), Random(seed = 42))

    @Test
    fun leastKnownDefinitionsComeFirst() = runBlocking {
        val session = buildSession("chapter")

        assertEquals(levels.size, session.size)
        assertEquals(session.map { it.level }.sortedBy { it.ordinal }, session.map { it.level })
        assertEquals(LearningLevel.NEW, session.first().level)
    }

    @Test
    fun otherChaptersAreIgnored() = runBlocking {
        assertEquals(0, buildSession("other").size)
    }
}
