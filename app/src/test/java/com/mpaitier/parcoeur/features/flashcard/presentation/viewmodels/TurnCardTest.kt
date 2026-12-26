package com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TurnCardTest {
    private val checked = FlashcardTrainingUiState(answer = "Le watt", isChecked = true)

    @Test
    fun `the card shows its answer once checked, then its question again, and back`() {
        assertTrue(checked.showsAnswer)
        val question = checked.turned()
        assertFalse(question.showsAnswer)
        assertTrue(question.isChecked)
        assertTrue(question.turned().showsAnswer)
    }

    @Test
    fun `the card does not turn before the answer is validated`() {
        val writing = FlashcardTrainingUiState(answer = "Le watt")
        assertFalse(writing.showsAnswer)
        assertEquals(writing, writing.turned())
    }

    @Test
    fun `the card does not turn while it leaves`() {
        val leaving = checked.copy(leaving = FlashcardResult.RIGHT)
        assertEquals(leaving, leaving.turned())
    }
}
