package com.mpaitier.parcoeur.features.year.domain.entities

// A year of study of the user. Its courses are split between its periods.
// color only marks the year in the list: the courses keep their own color.
// Two years can have the same level, after repeating a year for example.
data class StudyYear(
    val id: String,
    val level: StudyLevel,
    val naming: LevelNaming = LevelNaming.DEGREE,
    val color: Int = DEFAULT_COLOR,
    val periodType: PeriodType = PeriodType.SEMESTER,
    // Creation time in epoch milliseconds, orders two years of the same level
    val createdAt: Long = 0L
) {
    companion object {
        const val DEFAULT_COLOR: Int = 0xFF3F51B5.toInt()
    }
}

// A period of a year: where a course lives, and where the app opens.
// yearId is empty for the courses created before years existed.
data class YearPlace(val yearId: String, val period: Int) {
    val isUnplaced: Boolean get() = yearId.isEmpty()

    companion object {
        val UNPLACED = YearPlace(yearId = "", period = 0)
    }
}
