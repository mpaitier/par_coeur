package com.mpaitier.parcoeur.features.learning.domain.entities

// What the cards of a chapter or a course show besides the learned
// definitions: the flashcards learned (last result right) out of all of them,
// the most recent review of a definition or a flashcard, null if none, and how
// well both are known, together. learnedChapters is for a course only: its
// chapters fully learned, out of those with something to learn.
data class ReviewStats(
    val flashcards: LearningProgress = LearningProgress.EMPTY,
    val lastReviewedAt: Long? = null,
    val mastery: Mastery = Mastery.EMPTY,
    val learnedChapters: LearningProgress = LearningProgress.EMPTY
) {
    companion object {
        val EMPTY = ReviewStats()
    }
}
