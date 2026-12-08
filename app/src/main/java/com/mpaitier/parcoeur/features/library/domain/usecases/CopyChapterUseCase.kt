package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import kotlin.coroutines.cancellation.CancellationException

// Copies a shared chapter, its public definitions and flashcards at the end of one of the
// courses of the user. The teachers are not copied: they belong to the
// original course. Returns the id of the new chapter.
class CopyChapterUseCase(
    private val libraryRepository: LibraryRepository,
    private val addChapter: AddChapterUseCase,
    private val addDefinition: AddDefinitionUseCase,
    private val addFlashcard: AddFlashcardUseCase
) {
    suspend operator fun invoke(chapterId: String, targetCourseId: String): Result<String> {
        val source = libraryRepository.getChapter(chapterId).getOrElse { return Result.failure(it) }
        return try {
            val newChapterId = addChapter(targetCourseId, source.title, sourceId = source.id)
            source.definitions.forEach { addDefinition(newChapterId, it.term, it.content, sourceId = it.id) }
            source.flashcards.forEach { addFlashcard(newChapterId, it.question, it.answer, sourceId = it.id) }
            Result.success(newChapterId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
