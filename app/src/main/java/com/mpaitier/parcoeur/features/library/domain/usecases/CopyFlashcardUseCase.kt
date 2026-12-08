package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import kotlin.coroutines.cancellation.CancellationException

// Copies a shared flashcard into one of the chapters of the user, without
// its history. Returns the id of the new flashcard.
class CopyFlashcardUseCase(
    private val libraryRepository: LibraryRepository,
    private val addFlashcard: AddFlashcardUseCase
) {
    suspend operator fun invoke(flashcardId: String, targetChapterId: String): Result<String> {
        val source = libraryRepository.getFlashcard(flashcardId).getOrElse { return Result.failure(it) }
        return try {
            Result.success(addFlashcard(targetChapterId, source.question, source.answer, sourceId = source.id))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
