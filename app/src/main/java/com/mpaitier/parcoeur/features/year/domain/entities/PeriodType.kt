package com.mpaitier.parcoeur.features.year.domain.entities

// Season of a period, which gives its color
enum class Season {
    AUTUMN,
    WINTER,
    SPRING
}

// How a year is split. Periods are numbered from 1: S1 and S2, or T1, T2 and T3.
enum class PeriodType(val seasons: List<Season>) {
    SEMESTER(listOf(Season.AUTUMN, Season.SPRING)),
    TRIMESTER(listOf(Season.AUTUMN, Season.WINTER, Season.SPRING));

    val periods: IntRange get() = 1..seasons.size

    fun season(period: Int): Season = seasons[(period - 1).coerceIn(seasons.indices)]

    // The period of the other type in the same season: S1 <-> T1, S2 <-> T3.
    // T2 (winter) has no semester of its own and goes to S2.
    fun convert(period: Int, to: PeriodType): Int {
        val index = to.seasons.indexOf(season(period))
        return if (index >= 0) index + 1 else to.seasons.size
    }
}
