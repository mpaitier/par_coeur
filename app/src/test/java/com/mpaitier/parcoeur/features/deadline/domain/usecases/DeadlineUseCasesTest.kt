package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.settings.data.repositories.SettingsRepositoryImpl
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeadlineUseCasesTest {
    private val today = LocalDate.of(2027, 1, 10)
    private val repository = DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore()))
    private val getDeadlines = GetDeadlinesUseCase(repository)
    private val getNextDeadlines = GetNextDeadlinesUseCase(repository)
    private val addDeadline = AddDeadlineUseCase(repository)
    private val updateDeadline = UpdateDeadlineUseCase(repository)

    @Test
    fun `upcoming deadlines of a course, the closest first, past ones left out`() = runBlocking {
        addDeadline("course", "Oral", today.plusDays(20))
        addDeadline("course", "Passé", today.minusDays(1))
        addDeadline("course", "Partiel", today)
        addDeadline("other", "Autre cours", today.plusDays(1))

        val upcoming = GetUpcomingDeadlinesUseCase(repository)("course", today).first()

        assertEquals(listOf("Partiel", "Oral"), upcoming.map { it.title })
    }

    @Test
    fun deadlinesAreSortedByDate() = runBlocking {
        addDeadline("course", "Oral", today.plusDays(20))
        addDeadline("course", "Partiel", today.plusDays(3))
        addDeadline("other", "Autre cours", today.plusDays(1))

        assertEquals(listOf("Partiel", "Oral"), getDeadlines("course").first().map { it.title })
    }

    @Test
    fun nextDeadlineIgnoresPastOnesAndKeepsToday() = runBlocking {
        addDeadline("a", "Passé", today.minusDays(1))
        addDeadline("a", "Plus tard", today.plusDays(8))
        addDeadline("a", "Aujourd’hui", today)
        addDeadline("b", "Passé seulement", today.minusDays(4))

        val next = getNextDeadlines(today).first()
        assertEquals("Aujourd’hui", next["a"]?.title)
        assertNull(next["b"])
    }

    @Test
    fun updateChangesTitleAndDate() = runBlocking {
        val id = addDeadline("course", "Partiel", today)
        updateDeadline(id, " Examen ", today.plusDays(2), chapterIds = listOf("c1"), reminderDays = listOf(1, 3))

        val deadline = getDeadlines("course").first().single()
        assertEquals("Examen", deadline.title)
        assertEquals(today.plusDays(2), deadline.date)
        assertEquals(listOf("c1"), deadline.chapterIds)
        assertEquals(listOf(3, 1), deadline.reminderDays)
    }

    @Test
    fun deleteCourseDeletesItsDeadlines() = runBlocking {
        val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
        val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
        val definitionRepository =
            DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
        val deleteCourse = DeleteCourseUseCase(
            courseRepository = courseRepository,
            chapterRepository = chapterRepository,
            deadlineRepository = repository,
            deleteChapter = DeleteChapterUseCase(
                chapterRepository,
                definitionRepository,
                repository,
                inMemoryFlashcardRepository()
            )
        )
        val courseId = AddCourseUseCase(courseRepository)("Cours").id
        addDeadline(courseId, "Partiel", today)
        deleteCourse(courseId)

        assertTrue(getDeadlines(courseId).first().isEmpty())
    }

    @Test
    fun `reminders are positive, unique and the most distant first`() = runBlocking {
        addDeadline("course", "Partiel", today, reminderDays = listOf(1, 7, 0, 7, -2, 3))

        assertEquals(listOf(7, 3, 1), getDeadlines("course").first().single().reminderDays)
    }

    @Test
    fun `a new deadline reminds 7 days before by default`() = runBlocking {
        addDeadline("course", "Partiel", today)

        assertEquals(listOf(7), getDeadlines("course").first().single().reminderDays)
    }

    @Test
    fun `deleting a chapter removes it from the deadlines`() = runBlocking {
        val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
        val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
        val deleteChapter =
            DeleteChapterUseCase(chapterRepository, definitionRepository, repository, inMemoryFlashcardRepository())
        val chapterA = chapterRepository.addChapter("course", "A", position = 1)
        val chapterB = chapterRepository.addChapter("course", "B", position = 2)
        addDeadline("course", "Partiel", today, chapterIds = listOf(chapterA, chapterB))
        deleteChapter(chapterA)

        assertEquals(listOf(chapterB), getDeadlines("course").first().single().chapterIds)
    }

    @Test
    fun `details give the course and chapters of each deadline, without orphan deadlines`() = runBlocking {
        val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
        val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
        val getDetails = GetDeadlineDetailsUseCase(repository, courseRepository, chapterRepository)
        val course = AddCourseUseCase(courseRepository)("Biologie")
        val chapter = chapterRepository.addChapter(course.id, "La cellule", position = 1)
        addDeadline(course.id, "Partiel", today.plusDays(2), chapterIds = listOf(chapter))
        addDeadline("deleted-course", "Orphelin", today)

        val details = getDetails().first().single()
        assertEquals("Biologie", details.course.name)
        assertEquals(listOf("La cellule"), details.chapters.map { it.title })
    }

    @Test
    fun `reminders are sent at 9 am the right number of days before, past ones are skipped`() = runBlocking {
        val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
        val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
        val getDetails = GetDeadlineDetailsUseCase(repository, courseRepository, chapterRepository)
        // Now is today at 10:00: the reminder planned for today at 9:00 is already past
        val settings = SettingsRepositoryImpl(InMemoryListStore())
        val getReminders = GetUpcomingRemindersUseCase(getDetails, settings) { today.atTime(10, 0) }
        val course = AddCourseUseCase(courseRepository)("Biologie")
        addDeadline(course.id, "Partiel", today.plusDays(7), reminderDays = listOf(7, 3, 1))

        val reminders = getReminders().first()
        assertEquals(listOf(3, 1), reminders.map { it.daysBefore })
        assertEquals(today.plusDays(4).atTime(9, 0), reminders.first().triggerAt)
        assertEquals("Biologie", reminders.first().courseName)

        settings.setNotificationsEnabled(false)
        assertTrue(getReminders().first().isEmpty())
    }
}
