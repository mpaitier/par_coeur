package com.mpaitier.parcoeur.features.flashcard.domain.repositories

import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import kotlinx.coroutines.flow.Flow

interface FlashcardRepository {
    // Flashcards of every chapter
    fun getAllFlashcards(): Flow<List<Flashcard>>

    fun getFlashcards(chapterId: String): Flow<List<Flashcard>>

    fun getFlashcard(id: String): Flow<Flashcard?>

    // Returns the id of the created flashcard, which has no review yet.
    // It is public unless made private later; isShared tells whether its
    // chapter is in the library. sourceId is the library item it is copied from.
    suspend fun addFlashcard(
        chapterId: String,
        question: String,
        answer: String,
        isShared: Boolean = false,
        sourceId: String = ""
    ): String

    suspend fun updateFlashcard(id: String, question: String, answer: String)

    suspend fun setVisibility(id: String, isPublic: Boolean, isShared: Boolean)

    // Adds a review at the end of the history
    suspend fun recordReview(id: String, result: FlashcardResult, reviewedAt: Long)

    suspend fun deleteFlashcard(id: String)
}
