package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SetChapterVisibilityUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.SetDefinitionVisibilityUseCase
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisibilityUseCasesTest {
    private val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val flashcardRepository = inMemoryFlashcardRepository()
    private val addChapter = AddChapterUseCase(chapterRepository, courseRepository)
    private val addDefinition = AddDefinitionUseCase(definitionRepository, chapterRepository)
    private val setCourseVisibility =
        SetCourseVisibilityUseCase(courseRepository, chapterRepository, definitionRepository, flashcardRepository)
    private val setChapterVisibility =
        SetChapterVisibilityUseCase(chapterRepository, courseRepository, definitionRepository, flashcardRepository)
    private val setDefinitionVisibility = SetDefinitionVisibilityUseCase(definitionRepository, chapterRepository)

    private suspend fun chapter(id: String) = checkNotNull(chapterRepository.getChapter(id).first())

    private suspend fun definition(id: String) = checkNotNull(definitionRepository.getDefinition(id).first())

    private suspend fun newCourse(): String {
        courseRepository.addCourse(Course(id = COURSE_ID, name = "Biologie"))
        return COURSE_ID
    }

    @Test
    fun `everything starts private, chapters and definitions follow the course by default`() = runTest {
        val chapterId = addChapter(newCourse(), "La cellule")
        val definitionId = addDefinition(chapterId, "Mitose", "Division cellulaire")

        assertFalse(chapter(chapterId).isShared)
        assertFalse(definition(definitionId).isShared)
        assertTrue(chapter(chapterId).isPublic)

        setCourseVisibility(COURSE_ID, isPublic = true)

        assertTrue(chapter(chapterId).isShared)
        assertTrue(definition(definitionId).isShared)
    }

    @Test
    fun `a private chapter stays out of a public course, with its definitions`() = runTest {
        val chapterId = addChapter(newCourse(), "La cellule")
        val definitionId = addDefinition(chapterId, "Mitose", "Division cellulaire")
        setCourseVisibility(COURSE_ID, isPublic = true)

        setChapterVisibility(chapterId, isPublic = false)

        assertFalse(chapter(chapterId).isShared)
        assertFalse(definition(definitionId).isShared)
        assertTrue(definition(definitionId).isPublic)
    }

    @Test
    fun `a private course takes everything out but keeps the choices`() = runTest {
        val chapterId = addChapter(newCourse(), "La cellule")
        val privateId = addDefinition(chapterId, "Méiose", "Deux divisions")
        setDefinitionVisibility(privateId, isPublic = false)
        setCourseVisibility(COURSE_ID, isPublic = true)
        assertFalse(definition(privateId).isShared)

        setCourseVisibility(COURSE_ID, isPublic = false)
        assertFalse(chapter(chapterId).isShared)

        setCourseVisibility(COURSE_ID, isPublic = true)
        assertTrue(chapter(chapterId).isShared)
        assertFalse(definition(privateId).isShared)
    }

    @Test
    fun `items created in a public course are shared right away`() = runTest {
        newCourse()
        setCourseVisibility(COURSE_ID, isPublic = true)

        val chapterId = addChapter(COURSE_ID, "La cellule")
        val definitionId = addDefinition(chapterId, "Mitose", "Division cellulaire")

        assertTrue(chapter(chapterId).isShared)
        assertTrue(definition(definitionId).isShared)
    }

    private companion object {
        const val COURSE_ID = "course-1"
    }
}
