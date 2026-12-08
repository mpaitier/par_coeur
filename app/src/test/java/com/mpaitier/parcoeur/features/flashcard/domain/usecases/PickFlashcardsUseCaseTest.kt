package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PickFlashcardsUseCaseTest {
    private val pick = PickFlashcardsUseCase(Random(42))
    private val check = CheckFlashcardAnswerUseCase()

    private fun flashcard(id: String, chapterId: String = "a", vararg results: FlashcardResult) = Flashcard(
        id = id,
        chapterId = chapterId,
        question = "Question $id",
        answer = "Réponse",
        reviews = results.mapIndexed { index, result -> FlashcardReview(result, index.toLong()) }
    )

    private val flashcards = listOf(
        flashcard("new"),
        flashcard("wrong", "a", FlashcardResult.RIGHT, FlashcardResult.WRONG),
        flashcard("almost", "b", FlashcardResult.ALMOST),
        flashcard("right", "b", FlashcardResult.WRONG, FlashcardResult.RIGHT)
    )

    @Test
    fun `every status and every chapter by default`() {
        assertEquals(4, pick.count(flashcards, FlashcardFilter()))
        assertEquals(flashcards.map { it.id }.toSet(), pick.all(flashcards, FlashcardFilter()).toSet())
    }

    @Test
    fun `only the last result counts`() {
        val filter = FlashcardFilter(statuses = setOf(FlashcardStatus.WRONG, FlashcardStatus.NEW))

        assertEquals(setOf("new", "wrong"), pick.all(flashcards, filter).toSet())
    }

    @Test
    fun `chapters and statuses add up`() {
        val filter = FlashcardFilter(statuses = setOf(FlashcardStatus.RIGHT), chapterIds = setOf("b"))

        assertEquals(listOf("right"), pick.one(flashcards, filter))
        assertEquals(0, pick.count(flashcards, filter.copy(chapterIds = setOf("a"))))
    }

    @Test
    fun `nothing to pick without any status`() {
        assertTrue(pick.one(flashcards, FlashcardFilter(statuses = emptySet())).isEmpty())
    }

    @Test
    fun `only the exact answer is right on its own, surrounding spaces aside`() {
        assertTrue(check("Mitochondrie", "  Mitochondrie\n"))
        assertFalse(check("Mitochondrie", "mitochondrie"))
        assertFalse(check("Mitochondrie", "Mitochondries"))
        assertFalse(check("Mitochondrie", ""))
    }
}
