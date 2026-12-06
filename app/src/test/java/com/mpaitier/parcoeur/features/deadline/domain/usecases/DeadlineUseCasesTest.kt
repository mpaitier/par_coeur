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
        updateDeadline(id, " Examen ", today.plusDays(2))

        val deadline = getDeadlines("course").first().single()
        assertEquals("Examen", deadline.title)
        assertEquals(today.plusDays(2), deadline.date)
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
            deleteChapter = DeleteChapterUseCase(chapterRepository, definitionRepository)
        )
        val courseId = AddCourseUseCase(courseRepository)("Cours").id
        addDeadline(courseId, "Partiel", today)
        deleteCourse(courseId)

        assertTrue(getDeadlines(courseId).first().isEmpty())
    }
}
