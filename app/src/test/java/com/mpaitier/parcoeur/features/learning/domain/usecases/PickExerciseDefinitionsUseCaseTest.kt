package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PickExerciseDefinitionsUseCaseTest {
    private val pick = PickExerciseDefinitionsUseCase(Random(42))
    private val definitions = LearningLevel.entries.map { level ->
        Definition(id = level.name, chapterId = "c", term = level.name, content = "…", level = level)
    }

    @Test
    fun `only definitions between the two levels are drawn, bounds included`() {
        val drawn = pick.all(definitions, LearningLevel.LEVEL_1_MANY_BLANKS, LearningLevel.LEVEL_3_FEW_BLANKS)

        assertEquals(
            setOf("LEVEL_1_MANY_BLANKS", "LEVEL_2_FEW_BLANKS", "LEVEL_2_MANY_BLANKS", "LEVEL_3_FEW_BLANKS"),
            drawn.toSet()
        )
        assertEquals(4, drawn.size)
        assertEquals(4, pick.count(definitions, LearningLevel.LEVEL_1_MANY_BLANKS, LearningLevel.LEVEL_3_FEW_BLANKS))
    }

    @Test
    fun `one definition at random is one of the range`() {
        val drawn = pick.one(definitions, LearningLevel.NOT_STARTED, LearningLevel.LEVEL_1_FEW_BLANKS)

        assertEquals(1, drawn.size)
        assertTrue(drawn.single() in setOf("NOT_STARTED", "LEVEL_1_FEW_BLANKS"))
    }

    @Test
    fun `an empty range draws nothing`() {
        val learnedOnly = definitions.filter { it.level == LearningLevel.LEVEL_4 }

        assertTrue(pick.one(learnedOnly, LearningLevel.NOT_STARTED, LearningLevel.LEVEL_3_MANY_BLANKS).isEmpty())
        assertTrue(pick.all(emptyList(), LearningLevel.NOT_STARTED, LearningLevel.LEVEL_4).isEmpty())
    }
}
