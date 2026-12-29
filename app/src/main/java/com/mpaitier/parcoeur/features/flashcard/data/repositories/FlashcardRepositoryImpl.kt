package com.mpaitier.parcoeur.features.flashcard.data.repositories

import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.flashcard.data.datasources.FlashcardDataSource
import com.mpaitier.parcoeur.features.flashcard.data.mappers.toEntity
import com.mpaitier.parcoeur.features.flashcard.data.mappers.toModel
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.data.mappers.toImageModels
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// clock gives the current time in epoch milliseconds; tests replace it to control creation dates
class FlashcardRepositoryImpl(
    private val dataSource: FlashcardDataSource,
    private val clock: () -> Long = System::currentTimeMillis
) : FlashcardRepository {
    override fun getAllFlashcards(): Flow<List<Flashcard>> =
        dataSource.observeAllFlashcards().map { models -> models.map { it.toEntity() } }

    override fun getFlashcards(chapterId: String): Flow<List<Flashcard>> =
        getAllFlashcards().map { list -> list.filter { it.chapterId == chapterId } }

    override fun getFlashcard(id: String): Flow<Flashcard?> =
        getAllFlashcards().map { list -> list.firstOrNull { it.id == id } }

    override suspend fun addFlashcard(
        chapterId: String,
        question: String,
        answer: String,
        isShared: Boolean,
        sourceId: String,
        images: List<ElementImage>,
        hint: String,
        answerTemplate: String
    ): String {
        val id = UUID.randomUUID().toString()
        val flashcard = Flashcard(
            id = id,
            chapterId = chapterId,
            question = question,
            answer = answer,
            isShared = isShared,
            sourceId = sourceId,
            createdAt = clock(),
            images = images,
            hint = hint,
            answerTemplate = answerTemplate
        )
        dataSource.insert(flashcard.toModel())
        return id
    }

    override suspend fun updateFlashcard(
        id: String,
        question: String,
        answer: String,
        images: List<ElementImage>?,
        hint: String?,
        answerTemplate: String?
    ) {
        dataSource.updateText(
            id = id,
            question = question,
            answer = answer,
            images = images?.toImageModels(),
            hint = hint,
            answerTemplate = answerTemplate
        )
    }

    override suspend fun setVisibility(id: String, isPublic: Boolean, isShared: Boolean) {
        dataSource.updateVisibility(id = id, isPublic = isPublic, visibility = visibilityOf(isShared))
    }

    override suspend fun recordReview(id: String, result: FlashcardResult, reviewedAt: Long) {
        dataSource.addReview(id, FlashcardReview(result, reviewedAt).toModel())
    }

    override suspend fun correctLastReview(id: String, result: FlashcardResult) {
        dataSource.updateLastReview(id = id, result = result.name)
    }

    override suspend fun deleteFlashcard(id: String) {
        dataSource.delete(id)
    }
}
