package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.AddTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterUseCasesTest {
    private val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val addCourse = AddCourseUseCase(courseRepository)
    private val getChapters = GetChaptersUseCase(chapterRepository)
    private val getChapter = GetChapterUseCase(chapterRepository)
    private val addChapter = AddChapterUseCase(chapterRepository, courseRepository)
    private val renameChapter = RenameChapterUseCase(chapterRepository)
    private val definitionRepository =
        DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val deadlineRepository = DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore()))
    private val deleteChapter = DeleteChapterUseCase(
        chapterRepository,
        definitionRepository,
        deadlineRepository,
        inMemoryFlashcardRepository()
    )
    private val deleteCourse = DeleteCourseUseCase(
        courseRepository = courseRepository,
        chapterRepository = chapterRepository,
        deadlineRepository = deadlineRepository,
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
    fun newChapterKeepsTheTeachersOfItsCourseInTheirOrder() = runBlocking {
        val courseId = addCourse("A").id
        val addTeacher = AddTeacherUseCase(courseRepository)
        addTeacher(courseId, "Mme Curie")
        addTeacher(courseId, "M. Ohm")
        val (curie, ohm) = courseRepository.getCourseById(courseId).first()!!.teachers.map { it.id }

        val withTeachers = addChapter(courseId, "Radioactivité", teacherIds = listOf(ohm, "gone", curie))
        val withoutTeachers = addChapter(courseId, "Révisions")

        assertEquals(listOf(curie, ohm), getChapter(withTeachers).first()?.teacherIds)
        assertEquals(emptyList<String>(), getChapter(withoutTeachers).first()?.teacherIds)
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
