package com.mpaitier.parcoeur.features.definition.domain.entities

import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

data class Definition(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: LearningLevel
)
