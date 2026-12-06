package com.mpaitier.parcoeur.features.course.domain.entities

// How the chapters of a course are listed
enum class ChapterSortOrder {
    CREATION,
    ALPHABETICAL,

    // Only available when the course numbers its chapters
    NUMBER
}
