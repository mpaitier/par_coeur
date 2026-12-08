package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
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
}
