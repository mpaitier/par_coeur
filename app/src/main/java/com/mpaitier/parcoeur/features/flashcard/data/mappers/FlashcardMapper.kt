package com.mpaitier.parcoeur.features.flashcard.data.mappers

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PUBLIC
import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardReviewModel
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.image.data.mappers.toImageEntities
import com.mpaitier.parcoeur.features.image.data.mappers.toImageModels

// A review with an unknown result (corrupted data) is skipped instead of crashing
private fun FlashcardReviewModel.toEntity(): FlashcardReview? =
    FlashcardResult.entries.firstOrNull { it.name == result }?.let { FlashcardReview(it, reviewedAt) }

fun FlashcardReview.toModel(): FlashcardReviewModel =
    FlashcardReviewModel(result = result.name, reviewedAt = reviewedAt)

fun FlashcardModel.toEntity(): Flashcard = Flashcard(
    id = id,
    chapterId = chapterId,
    question = question,
    answer = answer,
    reviews = reviews.mapNotNull { it.toEntity() },
    isPublic = isPublic,
    isShared = visibility == VISIBILITY_PUBLIC,
    sourceId = sourceId,
    createdAt = createdAt,
    images = images.toImageEntities(),
    hint = hint,
    answerTemplate = answerTemplate
)

fun Flashcard.toModel(): FlashcardModel = FlashcardModel(
    id = id,
    chapterId = chapterId,
    question = question,
    answer = answer,
    reviews = reviews.map { it.toModel() },
    isPublic = isPublic,
    visibility = visibilityOf(isShared),
    sourceId = sourceId,
    createdAt = createdAt,
    images = images.toImageModels(),
    hint = hint,
    answerTemplate = answerTemplate
)
