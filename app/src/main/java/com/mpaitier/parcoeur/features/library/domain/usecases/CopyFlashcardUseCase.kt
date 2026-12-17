package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.CopyImagesUseCase
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import kotlin.coroutines.cancellation.CancellationException

// Copies a shared flashcard and its images into one of the chapters of the
// user, without its history. question rewrites the question of the copy (the
// original one when blank). Returns the id of the new flashcard.
class CopyFlashcardUseCase(
    private val libraryRepository: LibraryRepository,
    private val addFlashcard: AddFlashcardUseCase,
    private val copyImages: CopyImagesUseCase
) {
    suspend operator fun invoke(
        flashcardId: String,
        targetChapterId: String,
        question: String? = null
    ): Result<String> {
        val source = libraryRepository.getFlashcard(flashcardId).getOrElse { return Result.failure(it) }
        return try {
            val images = copyImages(source.images)
            val copyQuestion = copyName(question, source.question)
            Result.success(
                addFlashcard(
                    chapterId = targetChapterId,
                    question = copyQuestion,
                    answer = source.answer,
                    sourceId = source.id,
                    images = images,
                    hint = source.hint,
                    answerTemplate = source.answerTemplate
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
