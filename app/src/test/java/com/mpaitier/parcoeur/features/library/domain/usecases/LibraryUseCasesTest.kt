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
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.image.FakeImageRepository
import com.mpaitier.parcoeur.features.image.FakeImageUsageRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.usecases.CopyImagesUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveImageQuotaUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.library.FakeLibraryRepository
import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import com.mpaitier.parcoeur.features.library.domain.entities.PublicFlashcard
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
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
    private val flashcardRepository = inMemoryFlashcardRepository()
    private val addFlashcard = AddFlashcardUseCase(flashcardRepository, chapterRepository)
    private val imageRepository = FakeImageRepository()
    private val copyImages = CopyImagesUseCase(
        imageRepository,
        ObserveImageQuotaUseCase(definitionRepository, flashcardRepository, FakeImageUsageRepository())
    )
    private val sharedImage = ElementImage(
        url = "https://storage/images/author/cell.jpg",
        origin = ImageOrigin.UPLOAD,
        storagePath = "images/author/cell.jpg"
    )
    private val linkImage = ElementImage(url = "https://example.com/meiosis.png", origin = ImageOrigin.LINK)

    private val sharedCourse = PublicCourse(
        id = "shared-course",
        name = "Biologie",
        color = 0xFF4CAF50.toInt(),
        numberedChapters = true,
        chapterSortOrder = ChapterSortOrder.NUMBER,
        teachers = listOf(Teacher(id = "t1", name = "Mme Martin")),
        chapters = listOf(
            PublicChapter(
                id = "shared-chapter",
                title = "La division",
                position = 2,
                definitions = listOf(PublicDefinition("shared-mitose", "Mitose", "Division en deux cellules")),
                flashcards = listOf(PublicFlashcard("shared-card", "Combien de cellules après une mitose ?", "Deux"))
            ),
            PublicChapter(
                id = "shared-cell",
                title = "La cellule",
                position = 1,
                teacherIds = listOf("t1"),
                definitions = listOf(PublicDefinition("shared-noyau", "Noyau", "Compartiment qui contient l’ADN"))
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
        definitions = mapOf(
            "shared-definition" to PublicDefinition(
                "shared-definition",
                "Méiose",
                "Deux divisions successives",
                images = listOf(sharedImage, linkImage)
            )
        ),
        flashcards = mapOf(
            "shared-flashcard" to PublicFlashcard(
                "shared-flashcard",
                "Organite de l’ATP ?",
                "Mitochondrie",
                images = listOf(sharedImage),
                hint = "Centrale énergétique",
                answerTemplate = "Nom :"
            )
        )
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
    fun `search keeps one kind of item, and an empty search finds nothing`() = runTest {
        val search = SearchLibraryUseCase(library)

        assertEquals(listOf("Mitose"), search("Bio", LibraryItemType.DEFINITION).getOrThrow().map { it.title })
        assertEquals(listOf("Biologie"), search("bio", LibraryItemType.COURSE).getOrThrow().map { it.title })
        assertTrue(search(" , ", LibraryItemType.COURSE).getOrThrow().isEmpty())
    }

    @Test
    fun `items not added yet come first, and can be the only ones shown`() {
        val entries = listOf(
            entry(LibraryItemType.CHAPTER, "Anatomie", "Biologie"),
            entry(LibraryItemType.CHAPTER, "Zoologie", "Biologie"),
            entry(LibraryItemType.CHAPTER, "Botanique", "Biologie")
        )
        val added = AddedSources(chapterIds = setOf("Anatomie"))
        val arrange = ArrangeLibraryResultsUseCase()

        val all = arrange(entries, "bio", added, onlyNotAdded = false).related
        assertEquals(listOf("Botanique", "Zoologie", "Anatomie"), all.map { it.entry.title })
        assertEquals(listOf(false, false, true), all.map { it.alreadyAdded })

        val notAdded = arrange(entries, "bio", added, onlyNotAdded = true).related
        assertEquals(listOf("Botanique", "Zoologie"), notAdded.map { it.entry.title })
    }

    @Test
    fun `items matching by their own title come before those found through their course`() {
        val entries = listOf(
            entry(LibraryItemType.CHAPTER, "Composants", "Semi-conducteurs"),
            entry(LibraryItemType.CHAPTER, "Bases des semi-conducteurs", "Semi-conducteurs"),
            entry(LibraryItemType.CHAPTER, "Jonction PN", "Semi-conducteurs")
        )

        val results = ArrangeLibraryResultsUseCase()(entries, "semi", AddedSources(), onlyNotAdded = false)

        assertEquals(listOf("Bases des semi-conducteurs"), results.direct.map { it.entry.title })
        assertEquals(listOf("Composants", "Jonction PN"), results.related.map { it.entry.title })
    }

    @Test
    fun `a match on the teacher or the author is direct`() {
        val byAuthor = entry(LibraryItemType.CHAPTER, "Composants", "Électronique").copy(author = "Frakas")

        val results = ArrangeLibraryResultsUseCase()(listOf(byAuthor), "frak", AddedSources(), onlyNotAdded = false)

        assertEquals(listOf("Composants"), results.direct.map { it.entry.title })
        assertTrue(results.related.isEmpty())
    }

    @Test
    fun `a copied course marks itself, its chapters and its definitions as added`() = runTest {
        CopyCourseUseCase(
            library,
            courseRepository,
            chapterRepository,
            definitionRepository,
            flashcardRepository,
            copyImages
        )("shared-course")

        val added = ObserveAddedSourcesUseCase(
            courseRepository,
            chapterRepository,
            definitionRepository,
            flashcardRepository
        )().first()

        assertEquals(setOf("shared-course"), added.courseIds)
        assertEquals(setOf("shared-chapter", "shared-cell"), added.chapterIds)
        assertEquals(setOf("shared-mitose", "shared-noyau"), added.definitionIds)
        assertEquals(setOf("shared-card"), added.flashcardIds)
    }

    @Test
    fun `a copied course is private, with its chapters, teachers and definitions, without progress`() = runTest {
        val copy =
            CopyCourseUseCase(
                library,
                courseRepository,
                chapterRepository,
                definitionRepository,
                flashcardRepository,
                copyImages
            )

        val newCourseId = copy("shared-course", YearPlace("year", 2)).getOrThrow()

        val course = checkNotNull(courseRepository.getCourseById(newCourseId).first())
        assertEquals("Biologie", course.name)
        assertEquals(YearPlace("year", 2), YearPlace(course.yearId, course.period))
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

        val newChapterId = CopyChapterUseCase(
            library,
            addChapter,
            addDefinition,
            addFlashcard,
            copyImages
        )("shared-chapter", "mine").getOrThrow()

        val chapter = checkNotNull(chapterRepository.getChapter(newChapterId).first())
        assertEquals("La division", chapter.title)
        assertEquals("shared-chapter", chapter.sourceId)
        assertEquals(2, chapter.position)
        assertTrue(chapter.teacherIds.isEmpty())
        assertEquals(listOf("Mitose"), definitionRepository.getDefinitions(newChapterId).first().map { it.term })
        assertEquals(listOf("Deux"), flashcardRepository.getFlashcards(newChapterId).first().map { it.answer })
    }

    @Test
    fun `a flashcard is copied into one of my chapters, without history`() = runTest {
        courseRepository.addCourse(Course(id = "mine", name = "Révisions"))
        val chapterId = addChapter("mine", "La cellule")

        CopyFlashcardUseCase(library, addFlashcard, copyImages)("shared-flashcard", chapterId).getOrThrow()

        val flashcard = flashcardRepository.getFlashcards(chapterId).first().single()
        assertEquals("Organite de l’ATP ?", flashcard.question)
        assertEquals("Centrale énergétique", flashcard.hint)
        assertEquals("Nom :", flashcard.answerTemplate)
        assertEquals(listOf(ImageOrigin.COPY), flashcard.images.map { it.origin })
        assertEquals("shared-flashcard", flashcard.sourceId)
        assertTrue(flashcard.reviews.isEmpty())
        assertFalse(flashcard.isShared)
    }

    @Test
    fun `a definition is copied into one of my chapters`() = runTest {
        courseRepository.addCourse(Course(id = "mine", name = "Révisions"))
        val chapterId = addChapter("mine", "Division")

        CopyDefinitionUseCase(library, addDefinition, copyImages)("shared-definition", chapterId).getOrThrow()

        val definitions = definitionRepository.getDefinitions(chapterId).first()
        assertEquals(listOf("Méiose"), definitions.map { it.term })
        assertEquals("shared-definition", definitions.single().sourceId)
        // The sent file is duplicated in my folder, the link is kept as it is
        val images = definitions.single().images
        assertEquals(listOf(ImageOrigin.COPY, ImageOrigin.LINK), images.map { it.origin })
        assertTrue(images.first().storagePath in imageRepository.files)
        assertEquals(linkImage, images.last())
    }

    @Test
    fun `a copy takes the name typed by the user, or the original one when left blank`() = runTest {
        val copyCourse = CopyCourseUseCase(
            library,
            courseRepository,
            chapterRepository,
            definitionRepository,
            flashcardRepository,
            copyImages
        )
        val renamedId = copyCourse("shared-course", name = "  Bio L1  ").getOrThrow()
        val keptId = copyCourse("shared-course", name = "   ").getOrThrow()
        assertEquals("Bio L1", courseRepository.getCourseById(renamedId).first()?.name)
        assertEquals("Biologie", courseRepository.getCourseById(keptId).first()?.name)

        courseRepository.addCourse(Course(id = "mine", name = "Révisions"))
        val copyChapter = CopyChapterUseCase(library, addChapter, addDefinition, addFlashcard, copyImages)
        val chapterId = copyChapter("shared-chapter", "mine", title = "Mitose et méiose").getOrThrow()
        assertEquals("Mitose et méiose", chapterRepository.getChapter(chapterId).first()?.title)

        val copyDefinition = CopyDefinitionUseCase(library, addDefinition, copyImages)
        val copyFlashcard = CopyFlashcardUseCase(library, addFlashcard, copyImages)
        copyDefinition("shared-definition", chapterId, term = "Méiose (bio)")
        copyFlashcard("shared-flashcard", chapterId, question = "ATP ?")
        assertTrue("Méiose (bio)" in definitionRepository.getDefinitions(chapterId).first().map { it.term })
        assertTrue("ATP ?" in flashcardRepository.getFlashcards(chapterId).first().map { it.question })
    }

    @Test
    fun `copying an item that is not shared fails without writing anything`() = runTest {
        val result =
            CopyCourseUseCase(
                library,
                courseRepository,
                chapterRepository,
                definitionRepository,
                flashcardRepository,
                copyImages
            )("private")

        assertTrue(result.isFailure)
        assertTrue(courseRepository.getCourses().first().isEmpty())
    }
}
