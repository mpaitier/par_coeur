package com.mpaitier.parcoeur.features.flashcard.domain.usecases

// An answer is right on its own only when it is exactly the expected text.
// Spaces and line breaks around it do not count. Anything else is judged by
// the user: a typo can still mean the answer was known.
class CheckFlashcardAnswerUseCase {
    operator fun invoke(expected: String, given: String): Boolean = given.trim() == expected.trim()
}
