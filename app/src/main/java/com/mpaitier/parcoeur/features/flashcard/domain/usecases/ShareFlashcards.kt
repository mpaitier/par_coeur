package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import kotlinx.coroutines.flow.first

// After a change of a chapter, updates whether each of its flashcards is
// really in the library: the chapter is shared and the flashcard is public
suspend fun FlashcardRepository.shareFlashcards(chapterId: String, chapterShared: Boolean) {
    getFlashcards(chapterId).first().forEach { flashcard ->
        val shared = chapterShared && flashcard.isPublic
        if (shared != flashcard.isShared) setVisibility(flashcard.id, flashcard.isPublic, shared)
    }
}
