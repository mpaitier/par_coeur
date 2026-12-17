package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

// Changes the question and the answer. The history is kept.
// images replaces the images (already stored), hint and answerTemplate the
// optional texts (blank ones are saved empty); null keeps what is there.
class UpdateFlashcardUseCase(private val repository: FlashcardRepository) {
    suspend operator fun invoke(
        id: String,
        question: String,
        answer: String,
        images: List<ElementImage>? = null,
        hint: String? = null,
        answerTemplate: String? = null
    ) {
        val trimmedQuestion = question.trim()
        val trimmedAnswer = answer.trim()
        require(trimmedQuestion.isNotEmpty()) { "Question must not be blank" }
        require(trimmedAnswer.isNotEmpty()) { "Answer must not be blank" }
        repository.updateFlashcard(
            id = id,
            question = trimmedQuestion,
            answer = trimmedAnswer,
            images = images,
            hint = hint?.trim(),
            answerTemplate = answerTemplate?.trim()
        )
    }
}
