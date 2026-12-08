package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.domain.FakeCourseRepository
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetPlaceCoursesUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.MoveCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.year.data.repositories.YearRepositoryImpl
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.repositories.LastPlaceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YearUseCasesTest {
    private var time = 0L
    private val years = YearRepositoryImpl(InMemoryListStore())
    private val courses = FakeCourseRepository()
    private val addYear = AddYearUseCase(years) { ++time }
    private val addCourse = AddCourseUseCase(courses)

    private val lastPlace = object : LastPlaceRepository {
        var place: YearPlace? = null

        override fun get() = place

        override fun set(place: YearPlace) {
            this.place = place
        }

        override fun clear() {
            place = null
        }
    }

    @Test
    fun `years are sorted by level, then by creation`() = runTest {
        addYear(StudyLevel.FOURTH, LevelNaming.DEGREE, 0, PeriodType.SEMESTER)
        val first = addYear(StudyLevel.FIRST, LevelNaming.YEAR, 0, PeriodType.TRIMESTER)
        val repeated = addYear(StudyLevel.FIRST, LevelNaming.DEGREE, 0, PeriodType.SEMESTER)

        val list = GetYearsUseCase(years)().first()

        assertEquals(listOf(first.id, repeated.id), list.take(2).map { it.id })
        assertEquals(StudyLevel.FOURTH, list.last().level)
    }

    @Test
    fun `periods convert by season`() {
        assertEquals(1, PeriodType.SEMESTER.convert(1, PeriodType.TRIMESTER))
        assertEquals(3, PeriodType.SEMESTER.convert(2, PeriodType.TRIMESTER))
        assertEquals(1, PeriodType.TRIMESTER.convert(1, PeriodType.SEMESTER))
        assertEquals(2, PeriodType.TRIMESTER.convert(2, PeriodType.SEMESTER))
        assertEquals(2, PeriodType.TRIMESTER.convert(3, PeriodType.SEMESTER))
    }

    @Test
    fun `switching to trimesters moves the courses to the same season`() = runTest {
        val year = addYear(StudyLevel.SECOND, LevelNaming.DEGREE, 0, PeriodType.SEMESTER)
        val spring = addCourse("Droit", place = YearPlace(year.id, 2))
        val autumn = addCourse("Biologie", place = YearPlace(year.id, 1))

        UpdateYearUseCase(years, courses)(year.id, year.level, year.naming, 0, PeriodType.TRIMESTER)

        assertEquals(PeriodType.TRIMESTER, years.getYear(year.id).first()?.periodType)
        assertEquals(3, courses.getCourseById(spring.id).first()?.period)
        assertEquals(1, courses.getCourseById(autumn.id).first()?.period)
    }

    @Test
    fun `a period lists its own courses, unplaced courses have their own list`() = runTest {
        val year = addYear(StudyLevel.FIRST, LevelNaming.DEGREE, 0, PeriodType.SEMESTER)
        addCourse("Maths", place = YearPlace(year.id, 1))
        addCourse("Physique", place = YearPlace(year.id, 2))
        courses.addCourse(Course(id = "old", name = "Ancien"))
        val getCourses = GetPlaceCoursesUseCase(courses)

        assertEquals(listOf("Maths"), getCourses(YearPlace(year.id, 1)).first().map { it.name })
        assertEquals(listOf("Ancien"), getCourses(YearPlace.UNPLACED).first().map { it.name })

        MoveCourseUseCase(courses)("old", YearPlace(year.id, 1))
        assertEquals(setOf("Maths", "Ancien"), getCourses(YearPlace(year.id, 1)).first().map { it.name }.toSet())
    }

    @Test
    fun `deleting a year deletes its courses and forgets it as the last place`() = runTest {
        val year = addYear(StudyLevel.FIRST, LevelNaming.DEGREE, 0, PeriodType.SEMESTER)
        val other = addCourse("Autre")
        addCourse("Maths", place = YearPlace(year.id, 1))
        lastPlace.set(YearPlace(year.id, 1))
        val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
        val deadlineRepository = DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore()))
        val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
        val deleteCourse = DeleteCourseUseCase(
            courseRepository = courses,
            chapterRepository = chapterRepository,
            deadlineRepository = deadlineRepository,
            deleteChapter = DeleteChapterUseCase(
                chapterRepository,
                definitionRepository,
                deadlineRepository,
                inMemoryFlashcardRepository()
            )
        )

        DeleteYearUseCase(years, courses, deleteCourse, lastPlace)(year.id)

        assertTrue(GetYearsUseCase(years)().first().isEmpty())
        assertEquals(listOf(other.id), courses.getCourses().first().map { it.id })
        assertNull(lastPlace.get())
    }
}
