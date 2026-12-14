package com.mpaitier.parcoeur.features.backup.data

import com.mpaitier.parcoeur.features.backup.data.files.ArchiveEntry
import com.mpaitier.parcoeur.features.backup.data.files.BACKUP_JSON_NAME
import com.mpaitier.parcoeur.features.backup.data.files.backupJson
import com.mpaitier.parcoeur.features.backup.data.files.buildArchive
import com.mpaitier.parcoeur.features.backup.data.files.safeFileName
import com.mpaitier.parcoeur.features.backup.data.mappers.toBackup
import com.mpaitier.parcoeur.features.backup.data.mappers.toModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupModel
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFilesTest {
    private val stored = ElementImage(url = "https://storage/a.jpg", origin = ImageOrigin.UPLOAD, storagePath = "a")
    private val link = ElementImage(url = "https://example.com/b.png", origin = ImageOrigin.LINK)

    private val backup = AccountBackup(
        exportedAt = 42L,
        username = "mathias",
        school = "ISEN",
        promo = "2026",
        years = listOf(StudyYear("y1", StudyLevel.THIRD, LevelNaming.YEAR, 7, PeriodType.TRIMESTER, 3L)),
        courses = listOf(
            Course("c1", "Maths", teachers = listOf(Teacher("t1", "Mme Martin")), yearId = "y1", period = 2),
            Course(id = "c2", name = "Maths", yearId = "y1", period = 2),
            Course(id = "c3", name = "Histoire / Géo")
        ),
        chapters = listOf(
            Chapter(id = "h2", courseId = "c1", title = "Dérivées", position = 1),
            Chapter(id = "h1", courseId = "c1", title = "Limites", position = 0, teacherIds = listOf("t1")),
            Chapter(id = "h3", courseId = "c3", title = "1914", position = 0, isPublic = false, isShared = true)
        ),
        definitions = listOf(
            Definition(
                id = "d1",
                chapterId = "h1",
                term = "Limite",
                content = "Valeur approchée",
                level = LearningLevel.LEVEL_3_FEW_BLANKS,
                practiceDates = listOf(10L, 20L),
                images = listOf(stored, link)
            )
        ),
        flashcards = listOf(
            Flashcard(
                id = "f1",
                chapterId = "h3",
                question = "Début ?",
                answer = "1914",
                reviews = listOf(FlashcardReview(FlashcardResult.RIGHT, 30L)),
                createdAt = 5L,
                images = listOf(stored)
            )
        ),
        deadlines = listOf(Deadline("e1", "c1", "Partiel", LocalDate.of(2027, 1, 15), listOf("h1"), listOf(3)))
    )

    private val folders = BackupFolderNames(places = mapOf(("y1" to 2) to "3e année · T2"), unplaced = "Sans année")

    @Test
    fun `the JSON keeps every field`() {
        val json = backupJson.encodeToString(BackupModel.serializer(), backup.toModel())
        val read = backupJson.decodeFromString(BackupModel.serializer(), json).toBackup()

        // The storage path is not saved: a read image is only known by its address
        val expected = backup.copy(
            definitions = backup.definitions.map { it.copy(images = listOf(stored.copy(storagePath = ""), link)) },
            flashcards = backup.flashcards.map { it.copy(images = listOf(stored.copy(storagePath = ""))) }
        )
        assertEquals(expected, read)
    }

    @Test
    fun `unknown values take their default`() {
        val json = """
            {"app": "par-coeur", "version": 1, "futureField": true,
             "years": [{"id": "y", "level": "SIXTH", "naming": "?"}],
             "definitions": [{"id": "d", "chapterId": "c", "term": "t", "content": "", "level": "LEVEL_9"}],
             "deadlines": [{"id": "e", "courseId": "c", "title": "x", "date": "demain"}]}
        """.trimIndent()

        val read = backupJson.decodeFromString(BackupModel.serializer(), json).toBackup()

        assertEquals(StudyLevel.FIRST, read.years.single().level)
        assertEquals(LevelNaming.DEGREE, read.years.single().naming)
        assertEquals(LearningLevel.NOT_STARTED, read.definitions.single().level)
        assertTrue(read.deadlines.isEmpty())
    }

    @Test
    fun `the ZIP has a folder per place and course and a file per type of data`() {
        val paths = buildArchive(backup, folders).map { it.path }

        assertEquals(
            listOf(
                BACKUP_JSON_NAME,
                "3e année · T2/Maths/01 - Limites - définitions.md",
                "3e année · T2/Maths/échéances.md",
                "Sans année/Histoire _ Géo/01 - 1914 - flashcards.md",
                "images/1.jpg"
            ),
            paths
        )
    }

    @Test
    fun `two courses with the same name get different folders`() {
        val second = backup.copy(
            chapters = backup.chapters + Chapter("h4", "c2", "Suites", 0),
            definitions = backup.definitions + Definition("d2", "h4", "Suite", "", LearningLevel.NOT_STARTED)
        )

        val paths = buildArchive(second, folders).map { it.path }

        assertTrue("3e année · T2/Maths/01 - Limites - définitions.md" in paths)
        assertTrue("3e année · T2/Maths (2)/01 - Suites - définitions.md" in paths)
    }

    @Test
    fun `the files point to the images of the ZIP and the JSON knows their path`() {
        val entries = buildArchive(backup, folders)
        val definitions = entries.filterIsInstance<ArchiveEntry.Text>().single { it.path.endsWith("définitions.md") }
        val json = entries.filterIsInstance<ArchiveEntry.Text>().single { it.path == BACKUP_JSON_NAME }
        val image = entries.filterIsInstance<ArchiveEntry.Image>().single()

        assertTrue(definitions.content.contains("![](../../images/1.jpg)"))
        assertTrue(definitions.content.contains("![](https://example.com/b.png)"))
        assertTrue(definitions.content.contains("Niveau 2/4"))
        assertEquals(stored.url, image.url)
        val model = backupJson.decodeFromString(BackupModel.serializer(), json.content)
        assertEquals("images/1.jpg", model.definitions.single().images.first().file)
        assertEquals("", model.definitions.single().images.last().file)

        val read = model.toBackup(mapOf("images/1.jpg" to "file:///cache/1.img"))
        assertEquals(mapOf(stored.url to "file:///cache/1.img"), read.imageFiles)
    }

    @Test
    fun `file names are valid everywhere`() {
        assertEquals("a_b_c_d", safeFileName("a/b\\c:d"))
        assertEquals("Sans titre", safeFileName(" . "))
        assertEquals(60, safeFileName("x".repeat(100)).length)
    }
}
