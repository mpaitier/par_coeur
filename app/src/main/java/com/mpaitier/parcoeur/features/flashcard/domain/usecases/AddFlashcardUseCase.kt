package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import kotlinx.coroutines.flow.first

// A new flashcard is public by default: in the library right away when its chapter is.
// sourceId is the library item it is copied from, if any. images are already stored
// (see PrepareImagesUseCase) and go with the question. hint and answerTemplate
// are optional: blank ones are saved empty.
class AddFlashcardUseCase(
    private val repository: FlashcardRepository,
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(
        chapterId: String,
        question: String,
        answer: String,
        sourceId: String = "",
        images: List<ElementImage> = emptyList(),
        hint: String = "",
        answerTemplate: String = ""
    ): String {
        val trimmedQuestion = question.trim()
        val trimmedAnswer = answer.trim()
        require(trimmedQuestion.isNotEmpty()) { "Question must not be blank" }
        require(trimmedAnswer.isNotEmpty()) { "Answer must not be blank" }
        val chapterIsShared = chapterRepository.getChapter(chapterId).first()?.isShared == true
        return repository.addFlashcard(
            chapterId = chapterId,
            question = trimmedQuestion,
            answer = trimmedAnswer,
            isShared = chapterIsShared,
            sourceId = sourceId,
            images = images,
            hint = hint.trim(),
            answerTemplate = answerTemplate.trim()
        )
    }
}
