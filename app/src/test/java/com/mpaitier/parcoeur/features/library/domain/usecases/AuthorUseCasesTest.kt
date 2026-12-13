package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.library.FakeLibraryRepository
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthorUseCasesTest {
    private fun entry(type: LibraryItemType, title: String, ownerId: String = "user-frakas") = LibraryEntry(
        id = "${type.name}-$title",
        type = type,
        itemId = title,
        title = title,
        author = if (ownerId == "user-frakas") "Frakas" else "Anna",
        school = "ISEN",
        promo = "M2",
        ownerId = ownerId
    )

    private val library = FakeLibraryRepository(
        entries = listOf(
            entry(LibraryItemType.COURSE, "Électronique"),
            entry(LibraryItemType.COURSE, "Biologie"),
            entry(LibraryItemType.CHAPTER, "La cellule"),
            entry(LibraryItemType.DEFINITION, "Mitose"),
            entry(LibraryItemType.DEFINITION, "Méiose"),
            entry(LibraryItemType.COURSE, "Droit", ownerId = "user-anna")
        ),
        courses = mapOf(
            "shared" to PublicCourse(
                id = "shared",
                name = "Biologie",
                color = 0,
                numberedChapters = true,
                chapterSortOrder = ChapterSortOrder.NUMBER,
                teachers = emptyList(),
                chapters = listOf(
                    PublicChapter(id = "second", title = "La division", position = 2),
                    PublicChapter(id = "first", title = "La cellule", position = 1)
                )
            )
        )
    )

    @Test
    fun `the page of a user lists their courses by name, with what they share`() = runTest {
        val profile = GetAuthorProfileUseCase(library)("user-frakas").getOrThrow()

        assertEquals("Frakas", profile.username)
        assertEquals("ISEN", profile.school)
        assertEquals("M2", profile.promo)
        assertEquals(listOf("Biologie", "Électronique"), profile.courses.map { it.title })
        assertEquals(2, profile.count(LibraryItemType.COURSE))
        assertEquals(1, profile.count(LibraryItemType.CHAPTER))
        assertEquals(2, profile.count(LibraryItemType.DEFINITION))
        assertEquals(0, profile.count(LibraryItemType.FLASHCARD))
    }

    @Test
    fun `a user who shares nothing has an empty page`() = runTest {
        val profile = GetAuthorProfileUseCase(library)("user-nobody").getOrThrow()

        assertTrue(profile.isEmpty)
        assertEquals("", profile.username)
    }

    @Test
    fun `a shared course is read with its chapters in their order`() = runTest {
        val course = GetSharedCourseUseCase(library)("shared").getOrThrow()

        assertEquals(listOf("La cellule", "La division"), course.chapters.map { it.title })
        assertTrue(GetSharedCourseUseCase(library)("private").isFailure)
    }
}
