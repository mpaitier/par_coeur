package com.mpaitier.parcoeur.features.flashcard.data.models

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PRIVATE
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.serialization.Serializable

// What can be shared of a flashcard (Firestore collection "flashcards").
// The history belongs to each user and lives in FlashcardProgressModel.
@Serializable
data class FlashcardTextModel(
    val id: String,
    val chapterId: String,
    val question: String,
    val answer: String,
    val isPublic: Boolean = true,
    val visibility: String = VISIBILITY_PRIVATE,
    // Id of the library item it was copied from, empty otherwise
    val sourceId: String = "",
    // Creation time in epoch milliseconds, 0 when it was not recorded
    val createdAt: Long = 0L,
    // Images shown with the question, empty for the flashcards created before
    val images: List<ImageModel> = emptyList(),
    // Clue shown on demand while training, and generic part of the answer; empty when not written
    val hint: String = "",
    val answerTemplate: String = ""
)

// The result is stored as text (the enum name)
@Serializable
data class FlashcardReviewModel(val result: String, val reviewedAt: Long)

// History of the user on one flashcard (Firestore collection "flashcardProgress").
// No document until the first review.
@Serializable
data class FlashcardProgressModel(val flashcardId: String, val reviews: List<FlashcardReviewModel> = emptyList())

// A flashcard and the history of the user, put back together for the repository
data class FlashcardModel(
    val id: String,
    val chapterId: String,
    val question: String,
    val answer: String,
    val reviews: List<FlashcardReviewModel> = emptyList(),
    val isPublic: Boolean = true,
    val visibility: String = VISIBILITY_PRIVATE,
    val sourceId: String = "",
    val createdAt: Long = 0L,
    val images: List<ImageModel> = emptyList(),
    val hint: String = "",
    val answerTemplate: String = ""
)
