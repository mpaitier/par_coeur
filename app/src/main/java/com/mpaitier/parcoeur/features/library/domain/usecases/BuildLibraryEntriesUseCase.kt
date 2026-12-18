package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear

// Length of the start of a definition or of an answer shown in the library
private const val DETAIL_LENGTH = 280

// The library entries of the user: one per course, chapter, definition and flashcard
// really shared. Username, school and promo come from the profile, so a search
// on them finds what a user, a school or a class shared. The year and period
// of the course are copied too: the years stay private, the entries are not.
class BuildLibraryEntriesUseCase {
    operator fun invoke(
        courses: List<Course>,
        chapters: List<Chapter>,
        definitions: List<Definition>,
        profile: Profile,
        years: List<StudyYear> = emptyList(),
        flashcards: List<Flashcard> = emptyList()
    ): List<LibraryEntry> {
        val yearsById = years.associateBy { it.id }
        val coursesById = courses.associateBy { it.id }
        val chaptersById = chapters.associateBy { it.id }

        val courseEntries = courses.filter { it.isPublic }.map { course ->
            entry(
                type = LibraryItemType.COURSE,
                itemId = course.id,
                title = course.name,
                teachers = course.teachers.map { it.name },
                profile = profile
            ).placedIn(course, yearsById)
        }
        val chapterEntries = chapters.filter { it.isShared }.mapNotNull { chapter ->
            val course = coursesById[chapter.courseId] ?: return@mapNotNull null
            val teacherNames = course.teachers.filter { it.id in chapter.teacherIds }.map { it.name }
            entry(
                type = LibraryItemType.CHAPTER,
                itemId = chapter.id,
                title = chapter.title,
                courseName = course.name,
                teachers = teacherNames,
                profile = profile
            ).placedIn(course, yearsById)
        }
        val definitionEntries = definitions.filter { it.isShared }.mapNotNull { definition ->
            val chapter = chaptersById[definition.chapterId] ?: return@mapNotNull null
            val course = coursesById[chapter.courseId] ?: return@mapNotNull null
            entry(
                type = LibraryItemType.DEFINITION,
                itemId = definition.id,
                title = definition.term,
                courseName = course.name,
                chapterTitle = chapter.title,
                detail = definition.content.take(DETAIL_LENGTH),
                profile = profile
            ).placedIn(course, yearsById)
        }
        val flashcardEntries = flashcards.filter { it.isShared }.mapNotNull { flashcard ->
            val chapter = chaptersById[flashcard.chapterId] ?: return@mapNotNull null
            val course = coursesById[chapter.courseId] ?: return@mapNotNull null
            entry(
                type = LibraryItemType.FLASHCARD,
                itemId = flashcard.id,
                title = markdownToPlainText(flashcard.question),
                courseName = course.name,
                chapterTitle = chapter.title,
                detail = flashcard.answer.take(DETAIL_LENGTH),
                profile = profile
            ).placedIn(course, yearsById)
        }
        return courseEntries + chapterEntries + definitionEntries + flashcardEntries
    }

    private fun entry(
        type: LibraryItemType,
        itemId: String,
        title: String,
        profile: Profile,
        courseName: String = "",
        chapterTitle: String = "",
        detail: String = "",
        teachers: List<String> = emptyList()
    ) = LibraryEntry(
        // The type in the id keeps a course and a chapter with the same id apart
        id = "${type.name.lowercase()}-$itemId",
        type = type,
        itemId = itemId,
        title = title,
        courseName = courseName,
        chapterTitle = chapterTitle,
        detail = detail,
        teachers = teachers,
        school = profile.school,
        promo = profile.promo,
        author = profile.username,
        keywords = libraryKeywords(
            listOf(title, courseName, chapterTitle, profile.school, profile.promo, profile.username) + teachers
        )
    )

    // Copies the year and period of the course; nothing for a course without a year
    private fun LibraryEntry.placedIn(course: Course, yearsById: Map<String, StudyYear>): LibraryEntry {
        val year = yearsById[course.yearId] ?: return this
        return copy(level = year.level, naming = year.naming, periodType = year.periodType, period = course.period)
    }
}
