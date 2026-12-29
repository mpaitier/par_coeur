package com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingRoundTest {
    private val lastResults = listOf(FlashcardResult.WRONG, FlashcardResult.ALMOST, null)

    @Test
    fun `only the cards judged in the round have a result`() {
        val judged = mapOf(0 to RoundStep(result = FlashcardResult.RIGHT, previous = FlashcardResult.HINT))
        val steps = roundSteps(lastResults, judged = judged, doneBefore = 0)
        assertEquals(listOf(FlashcardResult.RIGHT, null, null), steps.map { it.result })
        assertEquals(listOf(true, false, false), steps.map { it.isDone })
        // The card judged keeps the result it had before, the others show their last one
        assertEquals(listOf(FlashcardResult.HINT, FlashcardResult.ALMOST, null), steps.map { it.previous })
    }

    @Test
    fun `the cards done before the app was killed have the result saved then`() {
        val steps = roundSteps(lastResults, judged = emptyMap(), doneBefore = 2)
        assertEquals(listOf(FlashcardResult.WRONG, FlashcardResult.ALMOST, null), steps.map { it.result })
    }

    @Test
    fun `another verdict takes the place of the first one`() {
        val first = FlashcardOutcome("a", "Question a", FlashcardResult.WRONG, position = 0)
        val second = FlashcardOutcome("b", "Question b", FlashcardResult.RIGHT, position = 1)
        val changed = first.copy(result = FlashcardResult.ALMOST)
        assertEquals(listOf(changed, second), listOf(first, second).withOutcome(changed))
    }

    @Test
    fun `the arrows only go to cards already judged`() {
        val steps = listOf(RoundStep(FlashcardResult.WRONG), RoundStep(), RoundStep())
        val first = FlashcardTrainingUiState(position = 1, total = 3, steps = steps)
        assertFalse(first.canGoBack)
        assertTrue(first.canGoForward)
        val second = first.copy(position = 2)
        assertTrue(second.canGoBack)
        assertFalse(second.canGoForward)
        assertEquals(2, second.remaining)
        // Not while a card leaves
        assertFalse(second.copy(leaving = FlashcardResult.WRONG).canGoBack)
    }
}
