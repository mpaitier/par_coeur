package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterFakeDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.course.data.datasources.CourseFakeDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineFakeDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionFakeDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterUseCasesTest {
    private val courseRepository = CourseRepositoryImpl(CourseFakeDataSource(initialCourses = emptyList()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterFakeDataSource(initialChapters = emptyList()))
    private val addCourse = AddCourseUseCase(courseRepository)
    private val getChapters = GetChaptersUseCase(chapterRepository)
    private val getChapter = GetChapterUseCase(chapterRepository)
    private val addChapter = AddChapterUseCase(chapterRepository)
    private val renameChapter = RenameChapterUseCase(chapterRepository)
    private val definitionRepository =
        DefinitionRepositoryImpl(DefinitionFakeDataSource(initialDefinitions = emptyList()))
    private val deleteChapter = DeleteChapterUseCase(chapterRepository, definitionRepository)
    private val deleteCourse = DeleteCourseUseCase(
        courseRepository = courseRepository,
        chapterRepository = chapterRepository,
        deadlineRepository = DeadlineRepositoryImpl(DeadlineFakeDataSource(initialDeadlines = emptyList())),
        deleteChapter = deleteChapter
    )

    @Test
    fun newChaptersGoAtTheEndOfTheirCourse() = runBlocking {
        val courseA = addCourse("A").id
        val courseB = addCourse("B").id
        addChapter(courseA, "Un")
        addChapter(courseB, "Autre cours")
        addChapter(courseA, "Deux")

        val chapters = getChapters(courseA).first()
        assertEquals(listOf("Un", "Deux"), chapters.map { it.title })
        assertEquals(listOf(1, 2), chapters.map { it.position })
    }

    @Test
    fun renameChapterTrimsTitle() = runBlocking {
        val courseId = addCourse("A").id
        val id = addChapter(courseId, "Intro")
        renameChapter(id, "  Introduction ")

        assertEquals("Introduction", getChapter(id).first()?.title)
    }

    @Test
    fun deleteCourseDeletesItsChapters() = runBlocking {
        val courseId = addCourse("A").id
        addChapter(courseId, "Un")
        addChapter(courseId, "Deux")
        deleteCourse(courseId)

        assertTrue(getChapters(courseId).first().isEmpty())
    }
}
