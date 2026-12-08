package com.mpaitier.parcoeur.features.learning.domain.entities

// What the cards of a chapter or a course show besides the learned
// definitions: the flashcards learned (last result right) out of all of them,
// and the most recent review of a definition or a flashcard, null if none
data class ReviewStats(val flashcards: LearningProgress = LearningProgress.EMPTY, val lastReviewedAt: Long? = null) {
    companion object {
        val EMPTY = ReviewStats()
    }
}
