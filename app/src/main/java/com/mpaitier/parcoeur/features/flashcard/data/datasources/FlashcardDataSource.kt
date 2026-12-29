package com.mpaitier.parcoeur.features.flashcard.data.datasources

import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardReviewModel
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.coroutines.flow.Flow

interface FlashcardDataSource {
    fun observeAllFlashcards(): Flow<List<FlashcardModel>>

    suspend fun insert(flashcard: FlashcardModel)

    // Replaces the question and the answer, and the images, the hint and the
    // answer template unless they are null
    suspend fun updateText(
        id: String,
        question: String,
        answer: String,
        images: List<ImageModel>? = null,
        hint: String? = null,
        answerTemplate: String? = null
    )

    suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String)

    suspend fun addReview(id: String, review: FlashcardReviewModel)

    // Changes the result of the last review, if there is one
    suspend fun updateLastReview(id: String, result: String)

    suspend fun delete(id: String)
}
