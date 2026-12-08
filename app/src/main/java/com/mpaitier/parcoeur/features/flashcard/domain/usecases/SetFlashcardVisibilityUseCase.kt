package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import kotlinx.coroutines.flow.first

// A public flashcard is only in the library when its chapter is shared
class SetFlashcardVisibilityUseCase(
    private val flashcardRepository: FlashcardRepository,
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(flashcardId: String, isPublic: Boolean) {
        val flashcard = flashcardRepository.getFlashcard(flashcardId).first() ?: return
        val chapterIsShared = chapterRepository.getChapter(flashcard.chapterId).first()?.isShared == true
        flashcardRepository.setVisibility(flashcardId, isPublic, chapterIsShared && isPublic)
    }
}
