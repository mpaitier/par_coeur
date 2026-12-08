package com.mpaitier.parcoeur.features.flashcard.data.datasources

import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardReviewModel
import kotlinx.coroutines.flow.Flow

interface FlashcardDataSource {
    fun observeAllFlashcards(): Flow<List<FlashcardModel>>

    suspend fun insert(flashcard: FlashcardModel)

    // Replaces the question and the answer
    suspend fun updateText(id: String, question: String, answer: String)

    suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String)

    suspend fun addReview(id: String, review: FlashcardReviewModel)

    suspend fun delete(id: String)
}
