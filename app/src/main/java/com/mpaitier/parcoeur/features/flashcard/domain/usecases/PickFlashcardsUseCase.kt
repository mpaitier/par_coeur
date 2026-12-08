package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import kotlin.random.Random

// Draws the flashcards of a series among those the filter keeps: one at
// random, or all of them in a random order
class PickFlashcardsUseCase(private val random: Random = Random.Default) {
    fun one(flashcards: List<Flashcard>, filter: FlashcardFilter): List<String> =
        listOfNotNull(kept(flashcards, filter).randomOrNull(random)?.id)

    fun all(flashcards: List<Flashcard>, filter: FlashcardFilter): List<String> =
        kept(flashcards, filter).shuffled(random).map { it.id }

    fun count(flashcards: List<Flashcard>, filter: FlashcardFilter): Int = kept(flashcards, filter).size

    private fun kept(flashcards: List<Flashcard>, filter: FlashcardFilter): List<Flashcard> {
        val chapterIds = filter.chapterIds
        return flashcards.filter { it.status in filter.statuses && (chapterIds == null || it.chapterId in chapterIds) }
    }
}
