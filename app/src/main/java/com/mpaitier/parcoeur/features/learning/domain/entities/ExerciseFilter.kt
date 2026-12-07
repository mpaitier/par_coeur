package com.mpaitier.parcoeur.features.learning.domain.entities

// Definitions kept by the learning games: those whose level is between from
// and to, bounds included, in the chosen chapters. chapterIds is null when
// there is nothing to choose, inside a chapter for instance.
data class ExerciseFilter(val from: LearningLevel, val to: LearningLevel, val chapterIds: Set<String>? = null)
