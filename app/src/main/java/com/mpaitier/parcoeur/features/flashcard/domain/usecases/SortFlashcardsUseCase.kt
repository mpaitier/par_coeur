package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import java.text.Collator
import java.util.Locale

// Orders the flashcards of a chapter. Ties are broken by question, A to Z, so
// the result is stable (flashcards created before the creation time was
// recorded all have 0).
class SortFlashcardsUseCase {
    private val collator = Collator.getInstance(Locale.FRENCH)
    private val byQuestion: Comparator<Flashcard> = compareBy(collator) { markdownToPlainText(it.question) }

    operator fun invoke(flashcards: List<Flashcard>, sort: FlashcardSort): List<Flashcard> = when (sort.order) {
        FlashcardSortOrder.QUESTION -> flashcards.sortedWith(byQuestion.directed(sort.ascending))

        FlashcardSortOrder.CREATION -> flashcards.sortedWith(
            compareBy<Flashcard> { it.createdAt }.directed(sort.ascending).then(byQuestion)
        )

        FlashcardSortOrder.LAST_RESULT -> {
            val (neverReviewed, reviewed) = flashcards.partition { it.status == FlashcardStatus.NEW }
            val byResult = compareBy<Flashcard> { resultRank(it.status) }.directed(sort.ascending)
            reviewed.sortedWith(byResult.then(byQuestion)) + neverReviewed.sortedWith(byQuestion)
        }
    }

    private fun resultRank(status: FlashcardStatus): Int = when (status) {
        FlashcardStatus.WRONG -> 0
        FlashcardStatus.ALMOST -> 1
        FlashcardStatus.HINT -> 2
        FlashcardStatus.RIGHT -> 3
        FlashcardStatus.NEW -> 4
    }
}

private fun <T> Comparator<T>.directed(ascending: Boolean): Comparator<T> = if (ascending) this else reversed()
