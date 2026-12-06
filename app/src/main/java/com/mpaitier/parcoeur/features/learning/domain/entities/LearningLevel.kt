package com.mpaitier.parcoeur.features.learning.domain.entities

// How well a definition is known, from never reviewed to learned
enum class LearningLevel {
    NEW,
    LEARNING,
    FAMILIAR,
    LEARNED;

    // A forgotten definition goes back to LEARNING.
    // A known one moves up to FAMILIAR, then to LEARNED if it is known again.
    fun afterReview(known: Boolean): LearningLevel = when {
        !known -> LEARNING
        this == NEW || this == LEARNING -> FAMILIAR
        else -> LEARNED
    }
}
