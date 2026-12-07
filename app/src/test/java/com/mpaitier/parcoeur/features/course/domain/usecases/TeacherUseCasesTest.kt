package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SetChapterTeachersUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeacherUseCasesTest {
    private val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val addTeacher = AddTeacherUseCase(courseRepository)
    private val renameTeacher = RenameTeacherUseCase(courseRepository)
    private val removeTeacher = RemoveTeacherUseCase(courseRepository, chapterRepository)
    private val setChapterTeachers = SetChapterTeachersUseCase(chapterRepository)

    private suspend fun teachers() = courseRepository.getCourseById(COURSE_ID).first()?.teachers.orEmpty()

    private suspend fun setUp() {
        courseRepository.addCourse(Course(id = COURSE_ID, name = "Biologie"))
    }

    @Test
    fun `teachers are added in order, trimmed, without duplicates or blanks`() = runTest {
        setUp()

        addTeacher(COURSE_ID, "  Mme Martin ")
        addTeacher(COURSE_ID, "M. Durand")
        addTeacher(COURSE_ID, "mme martin")
        addTeacher(COURSE_ID, "   ")

        assertEquals(listOf("Mme Martin", "M. Durand"), teachers().map { it.name })
    }

    @Test
    fun `renaming a teacher keeps its chapters`() = runTest {
        setUp()
        addTeacher(COURSE_ID, "Mme Martin")
        val teacherId = teachers().single().id
        val chapterId = chapterRepository.addChapter(COURSE_ID, "La cellule", position = 1)
        setChapterTeachers(chapterId, listOf(teacherId))

        renameTeacher(COURSE_ID, teacherId, "Mme Martin-Leroy")

        assertEquals("Mme Martin-Leroy", teachers().single().name)
        assertEquals(listOf(teacherId), chapterRepository.getChapter(chapterId).first()?.teacherIds)
    }

    @Test
    fun `removing a teacher removes it from its chapters`() = runTest {
        setUp()
        addTeacher(COURSE_ID, "Mme Martin")
        addTeacher(COURSE_ID, "M. Durand")
        val (martin, durand) = teachers().map { it.id }
        val chapterId = chapterRepository.addChapter(COURSE_ID, "La cellule", position = 1)
        setChapterTeachers(chapterId, listOf(martin, durand))

        removeTeacher(COURSE_ID, martin)

        assertEquals(listOf("M. Durand"), teachers().map { it.name })
        assertEquals(listOf(durand), chapterRepository.getChapter(chapterId).first()?.teacherIds)
    }

    @Test
    fun `a chapter without teachers is the default`() = runTest {
        setUp()
        val chapterId = chapterRepository.addChapter(COURSE_ID, "La cellule", position = 1)

        assertTrue(chapterRepository.getChapter(chapterId).first()?.teacherIds.orEmpty().isEmpty())
    }

    private companion object {
        const val COURSE_ID = "course-1"
    }
}
