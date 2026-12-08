package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository

// Changes the question and the answer. The history is kept.
class UpdateFlashcardUseCase(private val repository: FlashcardRepository) {
    suspend operator fun invoke(id: String, question: String, answer: String) {
        val trimmedQuestion = question.trim()
        val trimmedAnswer = answer.trim()
        require(trimmedQuestion.isNotEmpty()) { "Question must not be blank" }
        require(trimmedAnswer.isNotEmpty()) { "Answer must not be blank" }
        repository.updateFlashcard(id = id, question = trimmedQuestion, answer = trimmedAnswer)
    }
}
