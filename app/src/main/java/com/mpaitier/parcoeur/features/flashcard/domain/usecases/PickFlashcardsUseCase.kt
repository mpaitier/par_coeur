package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseOrder
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseSeries
import com.mpaitier.parcoeur.features.learning.domain.usecases.inExerciseOrder
import kotlin.random.Random

// Draws the flashcards of a series among those the filter keeps: one at
// random, or all of them in a random, creation or alphabetical order
class PickFlashcardsUseCase(private val random: Random = Random.Default) {
    fun pick(flashcards: List<Flashcard>, filter: FlashcardFilter, series: ExerciseSeries): List<String> =
        when (series) {
            ExerciseSeries.One -> one(flashcards, filter)
            is ExerciseSeries.All -> all(flashcards, filter, series.order)
        }

    fun one(flashcards: List<Flashcard>, filter: FlashcardFilter): List<String> =
        listOfNotNull(kept(flashcards, filter).randomOrNull(random)?.id)

    fun all(
        flashcards: List<Flashcard>,
        filter: FlashcardFilter,
        order: ExerciseOrder = ExerciseOrder.RANDOM
    ): List<String> = kept(flashcards, filter)
        .inExerciseOrder(order, random, createdAt = { it.createdAt }, label = { markdownToPlainText(it.question) })
        .map { it.id }

    fun count(flashcards: List<Flashcard>, filter: FlashcardFilter): Int = kept(flashcards, filter).size

    private fun kept(flashcards: List<Flashcard>, filter: FlashcardFilter): List<Flashcard> {
        val chapterIds = filter.chapterIds
        return flashcards.filter { it.status in filter.statuses && (chapterIds == null || it.chapterId in chapterIds) }
    }
}
