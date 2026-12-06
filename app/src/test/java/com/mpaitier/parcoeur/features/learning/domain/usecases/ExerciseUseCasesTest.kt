package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.DiffKind
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.ExercisePart
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseUseCasesTest {
    private val content = "Organite qui produit l’essentiel de l’énergie de la cellule par la respiration cellulaire."
    private val buildExercise = BuildExerciseUseCase(Random(seed = 1))
    private val check = CheckExerciseUseCase()

    private fun definition(level: LearningLevel) =
        Definition(id = "d", chapterId = "c", term = "Mitochondrie", content = content, level = level)

    @Test
    fun `the exercise matches the next step`() {
        assertEquals(ExerciseKind.PLACE_WORDS, buildExercise(definition(LearningLevel.NOT_STARTED)).kind)
        assertEquals(ExerciseKind.FIRST_LETTER, buildExercise(definition(LearningLevel.LEVEL_1_MANY_BLANKS)).kind)
        assertEquals(ExerciseKind.EMPTY_BLANKS, buildExercise(definition(LearningLevel.LEVEL_3_FEW_BLANKS)).kind)
        assertEquals(ExerciseKind.BLANK_PAGE, buildExercise(definition(LearningLevel.LEVEL_3_MANY_BLANKS)).kind)
        // Once learned, the blank page is offered again as training
        val training = buildExercise(definition(LearningLevel.LEVEL_4))
        assertEquals(ExerciseKind.BLANK_PAGE, training.kind)
        assertEquals(LearningLevel.LEVEL_4, training.targetLevel)
    }

    @Test
    fun `common and short words are never hidden`() {
        val exercise = buildExercise(definition(LearningLevel.LEVEL_1_FEW_BLANKS))
        val hidden = exercise.blanks.map { normalizeWord(it.answer) }

        assertTrue(hidden.none { it in setOf("qui", "de", "la", "par", "l") })
        // The text is rebuilt identically from its parts
        val rebuilt = exercise.parts.joinToString("") {
            when (it) {
                is ExercisePart.Text -> it.text
                is ExercisePart.Blank -> it.answer
            }
        }
        assertEquals(content, rebuilt)
    }

    @Test
    fun `many blanks hide more words than few blanks`() {
        // 7 important words: few = 2 blanks (a quarter, rounded), many = 4 blanks (half, rounded)
        val few = buildExercise(definition(LearningLevel.NOT_STARTED))
        val many = buildExercise(definition(LearningLevel.LEVEL_1_FEW_BLANKS))

        assertEquals(2, few.blanks.size)
        assertEquals(4, many.blanks.size)
        assertEquals(many.blanks.map { it.answer }.sorted(), many.choices.sorted())
    }

    @Test
    fun `answers are checked without case nor accents`() {
        assertTrue(isCorrectAnswer("énergie", " Energie "))
        assertFalse(isCorrectAnswer("énergie", "energies"))

        val exercise = buildExercise(definition(LearningLevel.LEVEL_2_FEW_BLANKS))
        val answers = exercise.blanks.associate { it.index to it.answer.uppercase() }
        assertTrue(check.isPassed(exercise, answers))
        assertFalse(check.isPassed(exercise, answers - exercise.blanks.first().index))
    }

    @Test
    fun `a blank page must be an exact copy`() {
        assertTrue(check.checkBlankPage(content, "  $content\n").isExact)

        val result = check.checkBlankPage("la cellule", "la celulle")
        assertFalse(result.isExact)
        assertEquals("la cellule", result.segments.filter { it.kind != DiffKind.EXTRA }.joinToString("") { it.text })
        assertEquals("la celulle", result.segments.filter { it.kind != DiffKind.MISSING }.joinToString("") { it.text })
    }

    @Test
    fun `accents and case count in a blank page`() {
        assertFalse(check.checkBlankPage("Énergie", "energie").isExact)
    }
}
