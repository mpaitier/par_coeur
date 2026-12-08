package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Use cases plugged on the real data layer (in-memory data source)
class CourseUseCasesTest {
    private val repository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val deadlineRepository = DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore()))
    private val getCourses = GetCoursesUseCase(repository)
    private val getCourse = GetCourseUseCase(repository)
    private val addCourse = AddCourseUseCase(repository)
    private val updateCourse = UpdateCourseUseCase(repository)
    private val deleteCourse = DeleteCourseUseCase(
        courseRepository = repository,
        chapterRepository = chapterRepository,
        deadlineRepository = deadlineRepository,
        deleteChapter = DeleteChapterUseCase(
            chapterRepository = chapterRepository,
            definitionRepository = definitionRepository,
            deadlineRepository = deadlineRepository,
            flashcardRepository = inMemoryFlashcardRepository()
        )
    )
    private val getCoursesProgress = GetCoursesProgressUseCase(chapterRepository, definitionRepository)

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
    fun `update changes name and color but keeps the id`() = runTest {
        val course = addCourse("Maths", color = 1)
        updateCourse(course.id, " Mathématiques ", color = 2, numberedChapters = false)

        val updated = getCourse(course.id).first()
        assertEquals("Mathématiques", updated?.name)
        assertEquals(2, updated?.color)
    }

    @Test
    fun `deleted course is gone`() = runTest {
        val course = addCourse("Physique")
        deleteCourse(course.id)

        assertNull(getCourse(course.id).first())
    }

    @Test
    fun `progress counts learned definitions of all chapters of a course`() = runTest {
        val course = addCourse("Biologie")
        val other = addCourse("Droit")
        val chapterA = chapterRepository.addChapter(course.id, "A", position = 1)
        val chapterB = chapterRepository.addChapter(course.id, "B", position = 2)
        val otherChapter = chapterRepository.addChapter(other.id, "C", position = 1)
        val learned = definitionRepository.addDefinition(chapterA, "Atome", "…")
        definitionRepository.addDefinition(chapterB, "Noyau", "…")
        definitionRepository.addDefinition(otherChapter, "Contrat", "…")
        definitionRepository.updateLevel(learned, LearningLevel.LEVEL_4)

        val progress = getCoursesProgress().first()
        assertEquals(LearningProgress(learned = 1, total = 2), progress[course.id])
        assertEquals(LearningProgress(learned = 0, total = 1), progress[other.id])
    }

    @Test
    fun `turning numbering off leaves the sort by number`() = runTest {
        val course = addCourse("Maths", numberedChapters = true)
        repository.updateChapterSortOrder(course.id, ChapterSortOrder.NUMBER)
        updateCourse(course.id, "Maths", color = course.color, numberedChapters = false)

        assertEquals(ChapterSortOrder.CREATION, getCourse(course.id).first()?.chapterSortOrder)
    }
}
