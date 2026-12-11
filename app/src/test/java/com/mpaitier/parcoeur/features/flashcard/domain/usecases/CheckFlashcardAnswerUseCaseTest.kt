package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckFlashcardAnswerUseCaseTest {
    private val check = CheckFlashcardAnswerUseCase()

    @Test
    fun `the markdown of the expected answer does not count`() {
        assertTrue(check(expected = "La **mitochondrie**", given = "La mitochondrie"))
        assertTrue(check(expected = "- ATP\n- ADP", given = "ATP\nADP"))
    }

    @Test
    fun `the text itself must still be exact`() {
        assertTrue(check(expected = "Mitochondrie", given = "  Mitochondrie\n"))
        assertFalse(check(expected = "**Mitochondrie**", given = "mitochondrie"))
    }
}
