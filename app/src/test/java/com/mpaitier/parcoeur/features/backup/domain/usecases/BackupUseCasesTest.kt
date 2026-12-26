package com.mpaitier.parcoeur.features.backup.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.image.FakeImageRepository
import com.mpaitier.parcoeur.features.image.FakeImageUsageRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveImageQuotaUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.year.data.repositories.YearRepositoryImpl
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupUseCasesTest {
    // The data of one account, on lists kept in memory
    private class Account(failingUploads: Set<String> = emptySet()) {
        val years = YearRepositoryImpl(InMemoryListStore())
        val courses = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
        val chapters = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
        val definitions = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
        val flashcards = inMemoryFlashcardRepository()
        val deadlines = DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore()))
        val images = FakeImageRepository(failingUris = failingUploads)
        val imageUsage = FakeImageUsageRepository()
        val profile = object : ProfileRepository {
            override val profile = MutableStateFlow(Profile(username = "mathias", school = "ISEN"))
            override val needsSetup = profile.map { false }

            override suspend fun saveProfile(profile: Profile) {
                this.profile.value = profile
            }

            override suspend fun claimUsername(username: String): Result<Unit> = Result.success(Unit)
        }

        fun build() = BuildBackupUseCase(
            dataLoaded = flowOf(true),
            years = years,
            courses = courses,
            chapters = chapters,
            definitions = definitions,
            flashcards = flashcards,
            deadlines = deadlines,
            profile = profile,
            clock = { 42L }
        )

        fun import() = ImportBackupUseCase(
            years = years,
            courses = courses,
            chapters = chapters,
            definitions = definitions,
            flashcards = flashcards,
            deadlines = deadlines,
            images = images,
            imageUsage = imageUsage,
            observeImageQuota = ObserveImageQuotaUseCase(definitions, flashcards, imageUsage)
        )
    }

    private val storedImage =
        ElementImage(url = "https://storage/old.jpg", origin = ImageOrigin.UPLOAD, storagePath = "old")
    private val linkImage = ElementImage(url = "https://example.com/a.png", origin = ImageOrigin.LINK)

    private fun uploaded(name: String) =
        ElementImage(url = "https://storage/$name", origin = ImageOrigin.UPLOAD, storagePath = name)

    // One year, a course placed in its first semester, two chapters with
    // definitions, a flashcard and a deadline, plus a course without a year
    private suspend fun Account.fill() {
        years.addYear(StudyYear(id = "y1", level = StudyLevel.FIRST, createdAt = 1L))
        courses.addCourse(
            Course(
                id = "c1",
                name = "Maths",
                teachers = listOf(Teacher("t1", "M. Dupont")),
                isPublic = true,
                yearId = "y1",
                period = 1
            )
        )
        courses.addCourse(Course(id = "c2", name = "Anglais"))
        val limits = chapters.addChapter("c1", "Limites", 0)
        chapters.setTeachers(limits, listOf("t1"))
        val series = chapters.addChapter("c1", "Séries", 1)
        chapters.setVisibility(series, isPublic = false, isShared = false)
        chapters.addChapter("c2", "Verbes", 0)
        val definition = definitions.addDefinition(limits, "Limite", "Valeur approchée", images = listOf(linkImage))
        definitions.recordExercise(definition, LearningLevel.LEVEL_1_FEW_BLANKS, 100L)
        definitions.recordExercise(definition, LearningLevel.LEVEL_2_FEW_BLANKS, 200L)
        definitions.addDefinition(series, "Série", "Somme", images = listOf(storedImage))
        val flashcard = flashcards.addFlashcard(
            limits,
            "lim 1/x ?",
            "0",
            hint = "x tend vers l’infini",
            answerTemplate = "Limite :"
        )
        flashcards.recordReview(flashcard, FlashcardResult.ALMOST, 300L)
        deadlines.addDeadline("c1", "Partiel", LocalDate.of(2027, 1, 15), listOf(limits), listOf(7, 1))
    }

    @Test
    fun `a backup holds everything with the profile`() = runTest {
        val account = Account().apply { fill() }

        val backup = account.build()()

        assertEquals(42L, backup.exportedAt)
        assertEquals("mathias", backup.username)
        assertEquals("ISEN", backup.school)
        assertEquals(1, backup.years.size)
        assertEquals(2, backup.courses.size)
        assertEquals(3, backup.chapters.size)
        assertEquals(2, backup.definitions.size)
        assertEquals(1, backup.flashcards.size)
        assertEquals(1, backup.deadlines.size)
    }

    @Test
    fun `an import adds everything to another account with its progress`() = runTest {
        val backup = Account().apply { fill() }.build()()
        val target = Account()
        target.courses.addCourse(Course(id = "existing", name = "Déjà là"))

        val summary = target.import()(backup)

        assertEquals(1, summary.years)
        assertEquals(2, summary.courses)
        assertEquals(3, summary.chapters)
        assertEquals(2, summary.definitions)
        assertEquals(1, summary.flashcards)
        assertEquals(1, summary.deadlines)

        // Added next to what was there, with new ids
        val courses = target.courses.getCourses().first()
        assertEquals(3, courses.size)
        assertTrue(courses.any { it.id == "existing" })
        val year = target.years.getYears().first().single()
        assertFalse(year.id == "y1")
        val maths = courses.single { it.name == "Maths" }
        assertFalse(maths.id == "c1")
        assertEquals(year.id, maths.yearId)
        assertEquals(1, maths.period)
        assertEquals(listOf(Teacher("t1", "M. Dupont")), maths.teachers)
        // Not published again
        assertFalse(maths.isPublic)

        val chapters = target.chapters.getAllChapters().first()
        val limits = chapters.single { it.title == "Limites" }
        assertEquals(maths.id, limits.courseId)
        assertEquals(listOf("t1"), limits.teacherIds)
        assertFalse(chapters.single { it.title == "Séries" }.isPublic)
        assertTrue(limits.isPublic)

        val definition = target.definitions.getAllDefinitions().first().single { it.term == "Limite" }
        assertEquals(limits.id, definition.chapterId)
        assertEquals(LearningLevel.LEVEL_2_FEW_BLANKS, definition.level)
        assertEquals(listOf(100L, 200L), definition.practiceDates)
        assertEquals(listOf(linkImage), definition.images)

        val flashcard = target.flashcards.getAllFlashcards().first().single()
        assertEquals(limits.id, flashcard.chapterId)
        assertEquals(listOf(FlashcardResult.ALMOST), flashcard.reviews.map { it.result })
        assertEquals(listOf(300L), flashcard.reviews.map { it.reviewedAt })
        assertEquals("x tend vers l’infini", flashcard.hint)
        assertEquals("Limite :", flashcard.answerTemplate)

        val deadline = target.deadlines.getAllDeadlines().first().single()
        assertEquals(maths.id, deadline.courseId)
        assertEquals(listOf(limits.id), deadline.chapterIds)
        assertEquals(listOf(7, 1), deadline.reminderDays)
    }

    @Test
    fun `a stored image is sent again from the ZIP`() = runTest {
        val backup = Account().apply { fill() }.build()()
            .copy(imageFiles = mapOf(storedImage.url to "file:///cache/1.img"))
        val target = Account()

        val summary = target.import()(backup)

        assertEquals(1, summary.uploadedImages)
        assertEquals(0, summary.linkedImages)
        val image = target.definitions.getAllDefinitions().first().single { it.term == "Série" }.images.single()
        assertEquals(ImageOrigin.UPLOAD, image.origin)
        assertEquals(1, target.images.files.size)
    }

    @Test
    fun `a stored image becomes a link without its file`() = runTest {
        val backup = Account().apply { fill() }.build()()
        val target = Account()

        val summary = target.import()(backup)

        assertEquals(0, summary.uploadedImages)
        assertEquals(1, summary.linkedImages)
        val image = target.definitions.getAllDefinitions().first().single { it.term == "Série" }.images.single()
        assertEquals(ElementImage(url = storedImage.url, origin = ImageOrigin.LINK), image)
    }

    @Test
    fun `a failed upload becomes a link`() = runTest {
        val backup = Account().apply { fill() }.build()()
            .copy(imageFiles = mapOf(storedImage.url to "file:///cache/1.img"))
        val target = Account(failingUploads = setOf("file:///cache/1.img"))

        val summary = target.import()(backup)

        assertEquals(1, summary.linkedImages)
        assertTrue(target.images.files.isEmpty())
    }

    @Test
    fun `the images over the limit stay links`() = runTest {
        val target = Account()
        // The account can only send one more image this week
        val chapter = target.chapters.addChapter("course", "Plein", 0)
        target.definitions.addDefinition(chapter, "Terme", "")
        target.imageUsage.recordSent(ImageLimits.MAX_SENT_PER_WEEK - 1)
        val images = (1..3).map { uploaded("new$it") }
        val backup = AccountBackup(
            exportedAt = 0L,
            username = "",
            school = "",
            promo = "",
            years = emptyList(),
            courses = listOf(Course(id = "c", name = "Images")),
            chapters = listOf(target.chapters.getAllChapters().first().single().copy(id = "ch", courseId = "c")),
            definitions = listOf(
                target.definitions.getAllDefinitions().first().first().copy(chapterId = "ch", images = images)
            ),
            flashcards = emptyList(),
            deadlines = emptyList(),
            imageFiles = images.associate { it.url to "file:///${it.storagePath}" }
        )

        val summary = target.import()(backup)

        assertEquals(1, summary.uploadedImages)
        assertEquals(2, summary.linkedImages)
        assertEquals(ImageLimits.MAX_SENT_PER_WEEK, target.imageUsage.sentThisWeek.value)
    }

    @Test
    fun `the elements of a missing parent are skipped`() = runTest {
        val backup = Account().apply { fill() }.build()()
        val orphans = backup.copy(courses = backup.courses.filter { it.name == "Anglais" }, years = emptyList())
        val target = Account()

        val summary = target.import()(orphans)

        assertEquals(1, summary.courses)
        assertEquals(1, summary.chapters)
        assertEquals(0, summary.definitions)
        assertEquals(0, summary.deadlines)
    }
}
