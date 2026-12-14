package com.mpaitier.parcoeur.features.learning.domain.entities

// Order of the items when a series takes all of them
enum class ExerciseOrder {
    RANDOM,

    // Oldest first; the items created before the time was recorded come first
    CREATION,
    ALPHABETICAL
}

// What a series of exercises takes among the items the filter keeps: one at
// random, or all of them in the chosen order
sealed interface ExerciseSeries {
    data object One : ExerciseSeries

    data class All(val order: ExerciseOrder) : ExerciseSeries
}
