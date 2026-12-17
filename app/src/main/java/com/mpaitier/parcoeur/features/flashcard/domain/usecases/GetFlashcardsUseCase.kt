package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Flashcards of a chapter, sorted by question like the definitions by term
class GetFlashcardsUseCase(private val repository: FlashcardRepository) {
    private val collator = Collator.getInstance(Locale.FRENCH)

    operator fun invoke(chapterId: String): Flow<List<Flashcard>> =
        repository.getFlashcards(chapterId).map { flashcards ->
            flashcards.sortedWith(compareBy(collator) { markdownToPlainText(it.question) })
        }
}
