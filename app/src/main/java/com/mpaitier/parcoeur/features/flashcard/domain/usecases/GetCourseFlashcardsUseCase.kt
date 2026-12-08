package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Flashcards of every chapter of a course
class GetCourseFlashcardsUseCase(
    private val chapterRepository: ChapterRepository,
    private val flashcardRepository: FlashcardRepository
) {
    operator fun invoke(courseId: String): Flow<List<Flashcard>> =
        combine(chapterRepository.getChapters(courseId), flashcardRepository.getAllFlashcards()) {
                chapters,
                flashcards
            ->
            val chapterIds = chapters.mapTo(HashSet()) { it.id }
            flashcards.filter { it.chapterId in chapterIds }
        }
}
