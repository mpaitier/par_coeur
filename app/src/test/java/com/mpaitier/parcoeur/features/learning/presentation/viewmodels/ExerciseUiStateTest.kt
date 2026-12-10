package com.mpaitier.parcoeur.features.learning.presentation.viewmodels

import com.mpaitier.parcoeur.features.learning.domain.entities.Exercise
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.ExercisePart
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseUiStateTest {
    private fun exercise(kind: ExerciseKind) = Exercise(
        definitionId = "d",
        term = "Mitochondrie",
        content = "Organite qui produit l’énergie de la cellule.",
        targetLevel = LearningLevel.LEVEL_3_FEW_BLANKS,
        kind = kind,
        parts = listOf(
            ExercisePart.Text("Organite qui "),
            ExercisePart.Blank(index = 0, answer = "produit"),
            ExercisePart.Text(" l’"),
            ExercisePart.Blank(index = 1, answer = "énergie"),
            ExercisePart.Text(" de la "),
            ExercisePart.Blank(index = 2, answer = "cellule"),
            ExercisePart.Text(".")
        ),
        choices = emptyList()
    )

    private fun checked(kind: ExerciseKind, correct: Set<Int>) = ExerciseUiState(
        exercise = exercise(kind),
        correctBlanks = correct,
        givenAnswers = mapOf(0 to "produit", 1 to "énregie", 2 to "noyau"),
        isLoading = false
    )

    @Test
    fun `typed blanks all right are decided and passed at once`() {
        val state = checked(ExerciseKind.EMPTY_BLANKS, correct = setOf(0, 1, 2))

        assertFalse(state.awaitsBlanksVerdict)
        assertTrue(state.isDecided)
        assertTrue(state.isPassed)
    }

    @Test
    fun `wrong typed blanks wait for the verdict of the user`() {
        val state = checked(ExerciseKind.FIRST_LETTER, correct = setOf(0))

        assertEquals(setOf(1, 2), state.wrongBlanks)
        assertTrue(state.awaitsBlanksVerdict)
        assertFalse(state.isDecided)
    }

    @Test
    fun `the verdict of the user decides the result`() {
        val state = checked(ExerciseKind.EMPTY_BLANKS, correct = setOf(0))
        val right = state.copy(blanksAccepted = true)
        val wrong = state.copy(blanksAccepted = false)

        assertTrue(right.isDecided)
        assertTrue(right.isPassed)
        assertTrue(wrong.isDecided)
        assertFalse(wrong.isPassed)
    }

    @Test
    fun `placed words are never judged`() {
        val state = checked(ExerciseKind.PLACE_WORDS, correct = setOf(0))

        assertFalse(state.awaitsBlanksVerdict)
        assertTrue(state.isDecided)
        assertFalse(state.isPassed)
    }
}
