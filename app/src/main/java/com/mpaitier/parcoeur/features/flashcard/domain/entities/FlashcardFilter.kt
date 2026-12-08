package com.mpaitier.parcoeur.features.flashcard.domain.entities

// Flashcards kept by the exercise: those whose status is chosen, in the chosen
// chapters. chapterIds is null when there is nothing to choose, inside a
// chapter for instance.
data class FlashcardFilter(
    val statuses: Set<FlashcardStatus> = FlashcardStatus.entries.toSet(),
    val chapterIds: Set<String>? = null
)
