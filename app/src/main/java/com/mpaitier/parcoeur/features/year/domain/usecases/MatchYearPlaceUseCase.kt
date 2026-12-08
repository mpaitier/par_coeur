package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace

// Where a course copied from the library goes by default: the user's year of
// the same level (same naming first, the latest created first), in the period
// of the same season. No matching year gives an empty yearId: the user picks
// or creates one.
class MatchYearPlaceUseCase {
    operator fun invoke(
        years: List<StudyYear>,
        level: StudyLevel?,
        naming: LevelNaming,
        periodType: PeriodType?,
        period: Int
    ): YearPlace {
        val sameLevel = years.filter { it.level == level }.sortedByDescending { it.createdAt }
        val year = sameLevel.firstOrNull { it.naming == naming } ?: sameLevel.firstOrNull()
            ?: return YearPlace(yearId = "", period = period)
        val matchedPeriod = when {
            periodType == null || period !in periodType.periods -> 1
            else -> periodType.convert(period, year.periodType)
        }
        return YearPlace(year.id, matchedPeriod)
    }
}
