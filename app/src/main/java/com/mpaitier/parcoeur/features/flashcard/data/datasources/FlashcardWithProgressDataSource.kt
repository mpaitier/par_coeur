package com.mpaitier.parcoeur.features.flashcard.data.datasources

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardProgressModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardReviewModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardTextModel
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Flashcards stored in two lists, like the definitions: the text, which can
// be shared, and the history of the user. Put back together here.
class FlashcardWithProgressDataSource(
    private val texts: ListStore<FlashcardTextModel>,
    private val progress: ListStore<FlashcardProgressModel>
) : FlashcardDataSource {

    override fun observeAllFlashcards(): Flow<List<FlashcardModel>> =
        combine(texts.items, progress.items) { textList, progressList ->
            val progressById = progressList.associateBy { it.flashcardId }
            textList.map { it.withProgress(progressById[it.id]) }
        }

    override suspend fun insert(flashcard: FlashcardModel) {
        texts.update { it + flashcard.toText() }
        if (flashcard.reviews.isNotEmpty()) {
            progress.update { list ->
                list.filterNot { it.flashcardId == flashcard.id } +
                    FlashcardProgressModel(flashcard.id, flashcard.reviews)
            }
        }
    }

    override suspend fun updateText(
        id: String,
        question: String,
        answer: String,
        images: List<ImageModel>?,
        hint: String?,
        answerTemplate: String?
    ) {
        texts.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        question = question,
                        answer = answer,
                        images = images ?: it.images,
                        hint = hint ?: it.hint,
                        answerTemplate = answerTemplate ?: it.answerTemplate
                    )
                } else {
                    it
                }
            }
        }
    }

    override suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String) {
        texts.update { list ->
            list.map { if (it.id == id) it.copy(isPublic = isPublic, visibility = visibility) else it }
        }
    }

    // Creates the progress on the first review
    override suspend fun addReview(id: String, review: FlashcardReviewModel) {
        progress.update { list ->
            val current = list.firstOrNull { it.flashcardId == id } ?: FlashcardProgressModel(id)
            list.filterNot { it.flashcardId == id } + current.copy(reviews = current.reviews + review)
        }
    }

    override suspend fun updateLastReview(id: String, result: String) {
        progress.update { list ->
            list.map { item ->
                val last = item.reviews.lastOrNull()
                if (item.flashcardId == id && last != null) {
                    item.copy(reviews = item.reviews.dropLast(1) + last.copy(result = result))
                } else {
                    item
                }
            }
        }
    }

    override suspend fun delete(id: String) {
        texts.update { list -> list.filterNot { it.id == id } }
        progress.update { list -> list.filterNot { it.flashcardId == id } }
    }
}

private fun FlashcardTextModel.withProgress(progress: FlashcardProgressModel?) = FlashcardModel(
    id = id,
    chapterId = chapterId,
    question = question,
    answer = answer,
    reviews = progress?.reviews.orEmpty(),
    isPublic = isPublic,
    visibility = visibility,
    sourceId = sourceId,
    createdAt = createdAt,
    images = images,
    hint = hint,
    answerTemplate = answerTemplate
)

private fun FlashcardModel.toText() = FlashcardTextModel(
    id = id,
    chapterId = chapterId,
    question = question,
    answer = answer,
    isPublic = isPublic,
    visibility = visibility,
    sourceId = sourceId,
    createdAt = createdAt,
    images = images,
    hint = hint,
    answerTemplate = answerTemplate
)
