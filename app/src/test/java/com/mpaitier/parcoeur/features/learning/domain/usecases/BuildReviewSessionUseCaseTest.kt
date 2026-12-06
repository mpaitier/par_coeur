package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildReviewSessionUseCaseTest {
    private val levels =
        listOf(
            "LEVEL_4",
            "NOT_STARTED",
            "LEVEL_2_MANY_BLANKS",
            "LEVEL_1_FEW_BLANKS",
            "NOT_STARTED",
            "LEVEL_4",
            "LEVEL_2_MANY_BLANKS"
        )
    private val definitions = levels.mapIndexed { index, level ->
        DefinitionModel(id = "$index", chapterId = "chapter", term = "T$index", content = "C", level = level)
    }
    private val dataSource = DefinitionLocalDataSource(InMemoryListStore(definitions))
    private val buildSession = BuildReviewSessionUseCase(DefinitionRepositoryImpl(dataSource), Random(seed = 42))

    @Test
    fun leastKnownDefinitionsComeFirst() = runBlocking {
        val session = buildSession("chapter")

        assertEquals(levels.size, session.size)
        assertEquals(session.map { it.level }.sortedBy { it.ordinal }, session.map { it.level })
        assertEquals(LearningLevel.NOT_STARTED, session.first().level)
    }

    @Test
    fun otherChaptersAreIgnored() = runBlocking {
        assertEquals(0, buildSession("other").size)
    }
}
