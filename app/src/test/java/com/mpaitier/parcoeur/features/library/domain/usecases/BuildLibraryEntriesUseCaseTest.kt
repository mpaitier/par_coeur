package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildLibraryEntriesUseCaseTest {
    private val build = BuildLibraryEntriesUseCase()
    private val martin = Teacher(id = "t1", name = "Mme Martin")
    private val durand = Teacher(id = "t2", name = "M. Durand")
    private val course = Course(id = "c1", name = "Biologie", teachers = listOf(martin, durand), isPublic = true)
    private val sharedChapter = Chapter(
        id = "ch1",
        courseId = "c1",
        title = "La cellule",
        position = 1,
        teacherIds = listOf("t2"),
        isShared = true
    )
    private val privateChapter = Chapter(id = "ch2", courseId = "c1", title = "Notes", position = 2, isPublic = false)
    private val definition = Definition(
        id = "d1",
        chapterId = "ch1",
        term = "Mitose",
        content = "Division cellulaire",
        level = LearningLevel.LEVEL_4,
        isShared = true
    )
    private val profile = Profile(username = "MonsieurQueue", school = "ISEN Nantes", promo = "M2")

    @Test
    fun `only shared items get an entry`() {
        val entries = build(
            courses = listOf(course, course.copy(id = "c2", isPublic = false)),
            chapters = listOf(sharedChapter, privateChapter),
            definitions = listOf(definition, definition.copy(id = "d2", isShared = false)),
            profile = profile
        )

        assertEquals(listOf("course-c1", "chapter-ch1", "definition-d1"), entries.map { it.id })
    }

    @Test
    fun `a shared flashcard gets an entry with its question and the start of its answer`() {
        val flashcard =
            Flashcard(id = "f1", chapterId = "ch1", question = "Organite de l’ATP ?", answer = "Mitochondrie")
        val entries = build(
            courses = listOf(course),
            chapters = listOf(sharedChapter),
            definitions = emptyList(),
            profile = profile,
            flashcards = listOf(flashcard.copy(isShared = true), flashcard.copy(id = "f2"))
        )

        val entry = entries.single { it.type == LibraryItemType.FLASHCARD }
        assertEquals("flashcard-f1", entry.id)
        assertEquals("Organite de l’ATP ?", entry.title)
        assertEquals("Mitochondrie", entry.detail)
        assertEquals("La cellule", entry.chapterTitle)
    }

    @Test
    fun `entries place the item and carry the teachers and the profile`() {
        val entries = build(listOf(course), listOf(sharedChapter), listOf(definition), profile).associateBy { it.type }

        assertEquals(listOf("Mme Martin", "M. Durand"), entries.getValue(LibraryItemType.COURSE).teachers)
        assertEquals(listOf("M. Durand"), entries.getValue(LibraryItemType.CHAPTER).teachers)
        assertEquals("Biologie", entries.getValue(LibraryItemType.CHAPTER).courseName)
        val definitionEntry = entries.getValue(LibraryItemType.DEFINITION)
        assertEquals("La cellule", definitionEntry.chapterTitle)
        assertEquals("Division cellulaire", definitionEntry.detail)
        assertEquals("ISEN Nantes", definitionEntry.school)
        assertEquals("MonsieurQueue", definitionEntry.author)
    }

    @Test
    fun `the keywords cover title, course, teachers, school, promo and author`() {
        val chapterEntry = build(listOf(course), listOf(sharedChapter), emptyList(), profile).last()

        listOf("cellule", "biologie", "durand", "isen", "nantes", "m2", "monsieurqueue").forEach {
            assertTrue(it, it in chapterEntry.keywords)
        }
    }

    @Test
    fun `entries carry the year and period of their course, none without a year`() {
        val year = StudyYear(id = "y1", level = StudyLevel.THIRD, periodType = PeriodType.TRIMESTER)
        val placed = course.copy(yearId = "y1", period = 2)

        val entries = build(listOf(placed), listOf(sharedChapter), emptyList(), profile, listOf(year))
        val withoutYear = build(listOf(course), emptyList(), emptyList(), profile, listOf(year)).single()

        assertTrue(entries.all { it.level == StudyLevel.THIRD && it.periodType == PeriodType.TRIMESTER })
        assertEquals(listOf(2, 2), entries.map { it.period })
        assertEquals(null, withoutYear.level)
    }
}
