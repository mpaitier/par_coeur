package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.Season
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear

// "L1" or "1re année"
@Composable
fun levelLabel(level: StudyLevel, naming: LevelNaming): String = stringResource(
    when (naming) {
        LevelNaming.DEGREE -> when (level) {
            StudyLevel.FIRST -> R.string.year_degree_1
            StudyLevel.SECOND -> R.string.year_degree_2
            StudyLevel.THIRD -> R.string.year_degree_3
            StudyLevel.FOURTH -> R.string.year_degree_4
            StudyLevel.FIFTH -> R.string.year_degree_5
        }

        LevelNaming.YEAR -> when (level) {
            StudyLevel.FIRST -> R.string.year_number_1
            StudyLevel.SECOND -> R.string.year_number_2
            StudyLevel.THIRD -> R.string.year_number_3
            StudyLevel.FOURTH -> R.string.year_number_4
            StudyLevel.FIFTH -> R.string.year_number_5
        }
    }
)

@Composable
fun yearLabel(year: StudyYear): String = levelLabel(year.level, year.naming)

// "S1" or "T3"
@Composable
fun periodLabel(type: PeriodType, period: Int): String = when (type) {
    PeriodType.SEMESTER -> stringResource(R.string.period_semester, period)
    PeriodType.TRIMESTER -> stringResource(R.string.period_trimester, period)
}

@Composable
fun periodTypeLabel(type: PeriodType): String = when (type) {
    PeriodType.SEMESTER -> stringResource(R.string.year_semesters)
    PeriodType.TRIMESTER -> stringResource(R.string.year_trimesters)
}

// "L1 · S1"
@Composable
fun yearPlaceLabel(year: StudyYear, period: Int): String =
    stringResource(R.string.year_place, yearLabel(year), periodLabel(year.periodType, period))

// Soft fixed colors of the seasons, the same in light and dark themes:
// maple leaves in autumn, ice in winter, cherry blossoms in spring
fun seasonColor(season: Season): Color = when (season) {
    Season.AUTUMN -> Color(0xFFF2A766)
    Season.WINTER -> Color(0xFFC4E4F2)
    Season.SPRING -> Color(0xFFF7C5D7)
}

// Dark text, readable on the three season colors
val SeasonContentColor = Color(0xFF2B2D33)
