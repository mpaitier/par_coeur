package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardSortRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SortFlashcardsUseCaseTest {
    private val sort = SortFlashcardsUseCase()
    private val repository = FlashcardSortRepositoryImpl(InMemoryListStore())
    private val getSort = GetFlashcardSortUseCase(repository)
    private val selectSort = SelectFlashcardSortUseCase(repository)

    private fun flashcard(question: String, createdAt: Long = 0L, vararg results: FlashcardResult) = Flashcard(
        id = question,
        chapterId = "chapter",
        question = question,
        answer = "Réponse",
        reviews = results.mapIndexed { index, result -> FlashcardReview(result, index.toLong()) },
        createdAt = createdAt
    )

    private fun questions(flashcards: List<Flashcard>, order: FlashcardSortOrder, ascending: Boolean) =
        sort(flashcards, FlashcardSort(order, ascending)).map { it.question }

    @Test
    fun `by question, accents sorted the French way`() {
        val flashcards = listOf(flashcard("Noyau"), flashcard("écorce"), flashcard("ADN"))

        assertEquals(listOf("ADN", "écorce", "Noyau"), questions(flashcards, FlashcardSortOrder.QUESTION, true))
        assertEquals(listOf("Noyau", "écorce", "ADN"), questions(flashcards, FlashcardSortOrder.QUESTION, false))
    }

    @Test
    fun `by question, Markdown signs ignored`() {
        val flashcards = listOf(flashcard("Noyau"), flashcard("**Mitose**"), flashcard("_ADN_"))

        assertEquals(
            listOf("_ADN_", "**Mitose**", "Noyau"),
            questions(flashcards, FlashcardSortOrder.QUESTION, true)
        )
    }

    @Test
    fun `by creation, older flashcards without a date last and by question`() {
        val flashcards = listOf(
            flashcard("Zygote"),
            flashcard("Ancienne"),
            flashcard("Récente", createdAt = 300),
            flashcard("Moyenne", createdAt = 200)
        )

        assertEquals(
            listOf("Récente", "Moyenne", "Ancienne", "Zygote"),
            questions(flashcards, FlashcardSortOrder.CREATION, false)
        )
        assertEquals(
            listOf("Ancienne", "Zygote", "Moyenne", "Récente"),
            questions(flashcards, FlashcardSortOrder.CREATION, true)
        )
    }

    @Test
    fun `by last result, never reviewed ones stay last`() {
        val flashcards = listOf(
            flashcard("Nouvelle"),
            flashcard("Vraie", 0, FlashcardResult.WRONG, FlashcardResult.RIGHT),
            flashcard("Fausse", 0, FlashcardResult.RIGHT, FlashcardResult.WRONG),
            flashcard("Presque", 0, FlashcardResult.ALMOST),
            flashcard("Aussi fausse", 0, FlashcardResult.WRONG)
        )

        assertEquals(
            listOf("Aussi fausse", "Fausse", "Presque", "Vraie", "Nouvelle"),
            questions(flashcards, FlashcardSortOrder.LAST_RESULT, true)
        )
        assertEquals(
            listOf("Vraie", "Presque", "Aussi fausse", "Fausse", "Nouvelle"),
            questions(flashcards, FlashcardSortOrder.LAST_RESULT, false)
        )
    }

    @Test
    fun `by last result, right with the hint between almost and right`() {
        val flashcards = listOf(
            flashcard("Vraie", 0, FlashcardResult.RIGHT),
            flashcard("Indice", 0, FlashcardResult.HINT),
            flashcard("Presque", 0, FlashcardResult.ALMOST)
        )

        assertEquals(
            listOf("Presque", "Indice", "Vraie"),
            questions(flashcards, FlashcardSortOrder.LAST_RESULT, true)
        )
    }

    @Test
    fun `alphabetical by default, the most recent first when picked, flipped when picked again`() = runTest {
        assertEquals(FlashcardSort(FlashcardSortOrder.QUESTION, ascending = true), getSort().first())

        selectSort(FlashcardSortOrder.CREATION)
        assertEquals(FlashcardSort(FlashcardSortOrder.CREATION, ascending = false), getSort().first())

        selectSort(FlashcardSortOrder.CREATION)
        assertEquals(FlashcardSort(FlashcardSortOrder.CREATION, ascending = true), getSort().first())

        selectSort(FlashcardSortOrder.LAST_RESULT)
        assertEquals(FlashcardSort(FlashcardSortOrder.LAST_RESULT, ascending = true), getSort().first())
    }
}
