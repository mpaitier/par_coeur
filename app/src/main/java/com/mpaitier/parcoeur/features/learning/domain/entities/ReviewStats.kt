package com.mpaitier.parcoeur.features.learning.domain.entities

// What the cards of a chapter or a course show besides the learned
// definitions: the flashcards learned (last result right) out of all of them,
// the most recent review of a definition or a flashcard, null if none, and how
// well both are known, together
data class ReviewStats(
    val flashcards: LearningProgress = LearningProgress.EMPTY,
    val lastReviewedAt: Long? = null,
    val mastery: Mastery = Mastery.EMPTY
) {
    companion object {
        val EMPTY = ReviewStats()
    }
}
