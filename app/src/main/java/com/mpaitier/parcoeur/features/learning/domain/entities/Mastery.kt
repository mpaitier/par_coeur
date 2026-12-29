package com.mpaitier.parcoeur.features.learning.domain.entities

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus

// How well the definitions and flashcards of a chapter or a course are known:
// how many in each state. A flashcard counts by its last result, a definition
// by its level (see masteryState).
data class Mastery(val counts: Map<FlashcardStatus, Int> = emptyMap()) {
    val total: Int get() = counts.values.sum()

    // Every definition and every flashcard is learned, and there is at least one
    val isAllLearned: Boolean get() = total > 0 && counts[FlashcardStatus.RIGHT] == total

    companion object {
        val EMPTY = Mastery()
    }
}

// ALMOST stands for a definition between its first and its last level
val LearningLevel.masteryState: FlashcardStatus
    get() = when {
        isLearned -> FlashcardStatus.RIGHT
        this == LearningLevel.NOT_STARTED -> FlashcardStatus.NEW
        else -> FlashcardStatus.ALMOST
    }
