package com.mpaitier.parcoeur.features.learning.domain.entities

// Number of learned definitions out of a total
data class LearningProgress(val learned: Int, val total: Int) {
    companion object {
        val EMPTY = LearningProgress(learned = 0, total = 0)
    }
}
