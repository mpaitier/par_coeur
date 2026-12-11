package com.mpaitier.parcoeur.features.flashcard.domain.repositories

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import kotlinx.coroutines.flow.Flow

// Order of the flashcards in a chapter, kept on the phone for every chapter
interface FlashcardSortRepository {
    fun getSort(): Flow<FlashcardSort>

    suspend fun setSort(sort: FlashcardSort)
}
