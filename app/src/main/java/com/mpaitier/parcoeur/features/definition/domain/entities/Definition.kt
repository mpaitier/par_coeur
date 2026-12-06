package com.mpaitier.parcoeur.features.definition.domain.entities

import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// practiceDates holds the time (epoch milliseconds) of every exercise done on the definition
data class Definition(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: LearningLevel,
    val practiceDates: List<Long> = emptyList()
) {
    val lastPracticedAt: Long? get() = practiceDates.maxOrNull()
}
