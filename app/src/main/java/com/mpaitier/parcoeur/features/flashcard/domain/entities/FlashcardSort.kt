package com.mpaitier.parcoeur.features.flashcard.domain.entities

// Orders offered for the flashcards of a chapter
enum class FlashcardSortOrder {
    // By question, A to Z when ascending
    QUESTION,

    // By creation time, oldest first when ascending
    CREATION,

    // By last result, wrong first when ascending; never reviewed ones always last
    LAST_RESULT;

    // Direction used when the order is picked: the most recent first for CREATION
    val defaultAscending: Boolean get() = this != CREATION
}

data class FlashcardSort(
    val order: FlashcardSortOrder = FlashcardSortOrder.QUESTION,
    val ascending: Boolean = order.defaultAscending
) {
    // Picking the order already used flips it, another order starts in its default direction
    fun select(newOrder: FlashcardSortOrder): FlashcardSort =
        if (newOrder == order) copy(ascending = !ascending) else FlashcardSort(newOrder)
}
