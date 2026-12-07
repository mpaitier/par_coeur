package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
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
        val filter = ExerciseFilter(LearningLevel.LEVEL_1_MANY_BLANKS, LearningLevel.LEVEL_3_FEW_BLANKS)
        val drawn = pick.all(definitions, filter)

        assertEquals(
            setOf("LEVEL_1_MANY_BLANKS", "LEVEL_2_FEW_BLANKS", "LEVEL_2_MANY_BLANKS", "LEVEL_3_FEW_BLANKS"),
            drawn.toSet()
        )
        assertEquals(4, drawn.size)
        assertEquals(4, pick.count(definitions, filter))
    }

    @Test
    fun `one definition at random is one of the range`() {
        val drawn = pick.one(definitions, ExerciseFilter(LearningLevel.NOT_STARTED, LearningLevel.LEVEL_1_FEW_BLANKS))

        assertEquals(1, drawn.size)
        assertTrue(drawn.single() in setOf("NOT_STARTED", "LEVEL_1_FEW_BLANKS"))
    }

    @Test
    fun `an empty range draws nothing`() {
        val learnedOnly = definitions.filter { it.level == LearningLevel.LEVEL_4 }

        val notLearned = ExerciseFilter(LearningLevel.NOT_STARTED, LearningLevel.LEVEL_3_MANY_BLANKS)

        assertTrue(pick.one(learnedOnly, notLearned).isEmpty())
        assertTrue(pick.all(emptyList(), ExerciseFilter(LearningLevel.NOT_STARTED, LearningLevel.LEVEL_4)).isEmpty())
    }

    @Test
    fun `only the chosen chapters are drawn`() {
        val twoChapters = listOf(
            Definition(id = "a", chapterId = "c1", term = "A", content = "…", level = LearningLevel.NOT_STARTED),
            Definition(id = "b", chapterId = "c2", term = "B", content = "…", level = LearningLevel.NOT_STARTED)
        )
        val everyLevel = ExerciseFilter(LearningLevel.NOT_STARTED, LearningLevel.LEVEL_4)

        assertEquals(listOf("b"), pick.all(twoChapters, everyLevel.copy(chapterIds = setOf("c2"))))
        assertEquals(0, pick.count(twoChapters, everyLevel.copy(chapterIds = emptySet())))
        assertEquals(2, pick.count(twoChapters, everyLevel))
    }
}
