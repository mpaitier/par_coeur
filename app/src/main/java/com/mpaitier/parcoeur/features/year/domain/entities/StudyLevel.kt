package com.mpaitier.parcoeur.features.year.domain.entities

// Year of study, from the first to the fifth year after the baccalauréat
enum class StudyLevel(val number: Int) {
    FIRST(1),
    SECOND(2),
    THIRD(3),
    FOURTH(4),
    FIFTH(5)
}

// How a level is named: DEGREE gives L1, L2, L3, M1, M2; YEAR gives
// "1re année" to "5e année"
enum class LevelNaming {
    DEGREE,
    YEAR
}
