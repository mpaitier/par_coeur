package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Use cases plugged on the real data layer (in-memory data source)
class CourseUseCasesTest {
    private val repository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val getCourses = GetCoursesUseCase(repository)
    private val getCourse = GetCourseUseCase(repository)
    private val addCourse = AddCourseUseCase(repository)
    private val renameCourse = RenameCourseUseCase(repository)
    private val deleteCourse = DeleteCourseUseCase(
        courseRepository = repository,
        chapterRepository = chapterRepository,
        deadlineRepository = DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore())),
        deleteChapter = DeleteChapterUseCase(
            chapterRepository = chapterRepository,
            definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
        )
    )

    @Test
    fun `course name is trimmed`() = runTest {
        val course = addCourse("  Chimie  ")

        assertEquals("Chimie", getCourse(course.id).first()?.name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank course name is rejected`() = runTest {
        addCourse("   ")
    }

    @Test
    fun `courses are sorted with French collation`() = runTest {
        addCourse("Histoire")
        addCourse("Économie")
        addCourse("anglais")

        assertEquals(listOf("anglais", "Économie", "Histoire"), getCourses().first().map { it.name })
    }

    @Test
    fun `rename keeps the id`() = runTest {
        val course = addCourse("Maths")
        renameCourse(course.id, "Mathématiques")

        assertEquals("Mathématiques", getCourse(course.id).first()?.name)
    }

    @Test
    fun `deleted course is gone`() = runTest {
        val course = addCourse("Physique")
        deleteCourse(course.id)

        assertNull(getCourse(course.id).first())
    }
}
