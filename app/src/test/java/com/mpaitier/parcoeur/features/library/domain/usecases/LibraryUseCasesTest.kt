package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.library.FakeLibraryRepository
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryUseCasesTest {
    private val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val addChapter = AddChapterUseCase(chapterRepository, courseRepository)
    private val addDefinition = AddDefinitionUseCase(definitionRepository, chapterRepository)

    private val sharedCourse = PublicCourse(
        name = "Biologie",
        color = 0xFF4CAF50.toInt(),
        numberedChapters = true,
        chapterSortOrder = ChapterSortOrder.NUMBER,
        teachers = listOf(Teacher(id = "t1", name = "Mme Martin")),
        chapters = listOf(
            PublicChapter(
                title = "La division",
                position = 2,
                definitions = listOf(PublicDefinition("Mitose", "Division en deux cellules identiques"))
            ),
            PublicChapter(
                title = "La cellule",
                position = 1,
                teacherIds = listOf("t1"),
                definitions = listOf(PublicDefinition("Noyau", "Compartiment qui contient l’ADN"))
            )
        )
    )
    private val library = FakeLibraryRepository(
        entries = listOf(
            entry(LibraryItemType.DEFINITION, "Mitose", "Biologie"),
            entry(LibraryItemType.COURSE, "Biologie", ""),
            entry(LibraryItemType.CHAPTER, "La cellule", "Biologie")
        ),
        courses = mapOf("shared-course" to sharedCourse),
        chapters = mapOf("shared-chapter" to sharedCourse.chapters.first()),
        definitions = mapOf("shared-definition" to PublicDefinition("Méiose", "Deux divisions successives"))
    )

    private fun entry(type: LibraryItemType, title: String, courseName: String) = LibraryEntry(
        id = "${type.name}-$title",
        type = type,
        itemId = title,
        title = title,
        courseName = courseName,
        keywords = libraryKeywords(listOf(title, courseName))
    )

    @Test
    fun `search lists courses, then chapters, then definitions`() = runTest {
        val results = SearchLibraryUseCase(library)("bio").getOrThrow()

        assertEquals(listOf("Biologie", "La cellule", "Mitose"), results.map { it.title })
    }

    @Test
    fun `search can keep one kind of item, and an empty search finds nothing`() = runTest {
        val search = SearchLibraryUseCase(library)

        assertEquals(listOf("Mitose"), search("Bio", LibraryItemType.DEFINITION).getOrThrow().map { it.title })
        assertTrue(search(" , ").getOrThrow().isEmpty())
    }

    @Test
    fun `a copied course is private, with its chapters, teachers and definitions, without progress`() = runTest {
        val copy = CopyCourseUseCase(library, courseRepository, chapterRepository, definitionRepository)

        val newCourseId = copy("shared-course").getOrThrow()

        val course = checkNotNull(courseRepository.getCourseById(newCourseId).first())
        assertEquals("Biologie", course.name)
        assertFalse(course.isPublic)
        assertEquals(listOf("Mme Martin"), course.teachers.map { it.name })
        val chapters = chapterRepository.getChapters(newCourseId).first()
        assertEquals(listOf("La cellule", "La division"), chapters.map { it.title })
        assertEquals(listOf("t1"), chapters.first().teacherIds)
        val definitions = definitionRepository.getAllDefinitions().first()
        assertEquals(setOf("Mitose", "Noyau"), definitions.map { it.term }.toSet())
        assertTrue(definitions.all { it.level == LearningLevel.NOT_STARTED && !it.isShared })
    }

    @Test
    fun `a chapter is copied at the end of one of my courses`() = runTest {
        courseRepository.addCourse(Course(id = "mine", name = "Révisions"))
        addChapter("mine", "Déjà là")

        val newChapterId = CopyChapterUseCase(library, addChapter, addDefinition)("shared-chapter", "mine").getOrThrow()

        val chapter = checkNotNull(chapterRepository.getChapter(newChapterId).first())
        assertEquals("La division", chapter.title)
        assertEquals(2, chapter.position)
        assertTrue(chapter.teacherIds.isEmpty())
        assertEquals(listOf("Mitose"), definitionRepository.getDefinitions(newChapterId).first().map { it.term })
    }

    @Test
    fun `a definition is copied into one of my chapters`() = runTest {
        courseRepository.addCourse(Course(id = "mine", name = "Révisions"))
        val chapterId = addChapter("mine", "Division")

        CopyDefinitionUseCase(library, addDefinition)("shared-definition", chapterId).getOrThrow()

        assertEquals(listOf("Méiose"), definitionRepository.getDefinitions(chapterId).first().map { it.term })
    }

    @Test
    fun `copying an item that is not shared fails without writing anything`() = runTest {
        val result = CopyCourseUseCase(library, courseRepository, chapterRepository, definitionRepository)("private")

        assertTrue(result.isFailure)
        assertTrue(courseRepository.getCourses().first().isEmpty())
    }
}
