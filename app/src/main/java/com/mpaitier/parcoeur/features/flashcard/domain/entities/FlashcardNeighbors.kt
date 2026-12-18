package com.mpaitier.parcoeur.features.flashcard.domain.entities

// Place of a flashcard among those of its chapter, in the order chosen for the
// chapter list: the ones before and after it (null at the ends), its position
// from 1 and how many there are
data class FlashcardNeighbors(val previousId: String?, val nextId: String?, val position: Int, val total: Int)
