package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import org.junit.Assert.assertEquals
import org.junit.Test

class MatchYearPlaceUseCaseTest {
    private val match = MatchYearPlaceUseCase()
    private val l1 = StudyYear(id = "l1", level = StudyLevel.FIRST, createdAt = 1)
    private val firstYear = StudyYear(
        id = "first",
        level = StudyLevel.FIRST,
        naming = LevelNaming.YEAR,
        periodType = PeriodType.TRIMESTER,
        createdAt = 2
    )

    @Test
    fun `the year of the same level and naming is preferred`() {
        val place = match(listOf(l1, firstYear), StudyLevel.FIRST, LevelNaming.DEGREE, PeriodType.SEMESTER, 2)

        assertEquals(YearPlace("l1", 2), place)
    }

    @Test
    fun `another naming of the level is accepted, in the period of the same season`() {
        val place = match(listOf(firstYear), StudyLevel.FIRST, LevelNaming.DEGREE, PeriodType.SEMESTER, 2)

        assertEquals(YearPlace("first", 3), place)
    }

    @Test
    fun `no year of that level leaves the year to choose`() {
        val place = match(listOf(l1), StudyLevel.FOURTH, LevelNaming.DEGREE, PeriodType.SEMESTER, 1)

        assertEquals("", place.yearId)
    }

    @Test
    fun `an item without a year goes to the first period of the matching year`() {
        assertEquals("", match(listOf(l1), null, LevelNaming.DEGREE, null, 0).yearId)
        assertEquals(YearPlace("l1", 1), match(listOf(l1), StudyLevel.FIRST, LevelNaming.DEGREE, null, 0))
    }
}
