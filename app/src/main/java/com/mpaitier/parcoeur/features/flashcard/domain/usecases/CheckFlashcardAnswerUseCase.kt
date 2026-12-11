package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText

// An answer is right on its own only when it is exactly the expected text.
// Spaces and line breaks around it do not count, nor does the Markdown of the
// expected answer: it is compared without its formatting. Anything else is judged
// by the user: a typo can still mean the answer was known.
class CheckFlashcardAnswerUseCase {
    operator fun invoke(expected: String, given: String): Boolean =
        markdownToPlainText(given).trim() == markdownToPlainText(expected).trim()
}
