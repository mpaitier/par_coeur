package com.mpaitier.parcoeur.features.flashcard.domain.entities

// Place of a flashcard among those of its chapter, in the order chosen for the
// chapter list: the ones before and after it, its position from 1 and how many
// there are. The arrows loop: before the first comes the last, after the last
// the first. previousId and nextId are null when the flashcard is alone.
data class FlashcardNeighbors(val previousId: String?, val nextId: String?, val position: Int, val total: Int)

// A flashcard and its place in its chapter
data class FlashcardPlace(val flashcard: Flashcard, val neighbors: FlashcardNeighbors)
