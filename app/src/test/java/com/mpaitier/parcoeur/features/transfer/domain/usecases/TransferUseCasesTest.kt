package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.UpdateDefinitionUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.UpdateFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFormat
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportPlan
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportResult
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermReplacement
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransferUseCasesTest {
    private val courses = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapters = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val definitions = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val flashcards = inMemoryFlashcardRepository()

    private val importTerms = ImportTermsUseCase(
        addDefinition = AddDefinitionUseCase(definitions, chapters),
        updateDefinition = UpdateDefinitionUseCase(definitions),
        addFlashcard = AddFlashcardUseCase(flashcards, chapters),
        updateFlashcard = UpdateFlashcardUseCase(flashcards)
    )
    private val export = BuildTermExportUseCase(courses, chapters, definitions, flashcards)

    @Test
    fun `an import adds in order and replaces the text only`() = runTest {
        val chapterId = chapters.addChapter("course", "Cellule", position = 1)
        val existingId = definitions.addDefinition(chapterId, "Mitose", "ancienne")
        definitions.updateLevel(existingId, LearningLevel.LEVEL_4)
        val plan = TermImportPlan(
            additions = listOf(TermEntry("ADN", "molécule"), TermEntry("ARN", "copie")),
            replacements = listOf(TermReplacement(existingId, "Mitose", "nouvelle")),
            ignored = 0
        )

        val result = importTerms(chapterId, TransferKind.DEFINITIONS, plan)

        assertEquals(TermImportResult(added = 2, replaced = 1), result)
        val list = definitions.getDefinitions(chapterId).first()
        assertEquals(listOf("Mitose", "ADN", "ARN"), list.map { it.term })
        assertEquals("nouvelle", list.first().content)
        assertEquals(LearningLevel.LEVEL_4, list.first().level)
    }

    @Test
    fun `an import can fill the flashcards`() = runTest {
        val chapterId = chapters.addChapter("course", "Cellule", position = 1)
        val plan = TermImportPlan(additions = listOf(TermEntry("Q ?", "R")), replacements = emptyList(), ignored = 0)

        importTerms(chapterId, TransferKind.FLASHCARDS, plan)

        val cards = flashcards.getFlashcards(chapterId).first()
        assertEquals(listOf("Q ?" to "R"), cards.map { it.question to it.answer })
        assertEquals(emptyList<Any>(), definitions.getDefinitions(chapterId).first())
    }

    @Test
    fun `a chapter exports its definitions in one file`() = runTest {
        val chapterId = chapters.addChapter("course", "Cellule", position = 1)
        definitions.addDefinition(chapterId, "Mitose", "division")

        val file = export.chapter(chapterId, TransferKind.DEFINITIONS, ExportFormat.TEXT)

        assertEquals("Cellule - définitions", file?.name)
        assertEquals("txt", file?.extension)
        assertEquals("Mitose\tdivision\n", file?.content)
        assertNull(export.chapter(chapterId, TransferKind.FLASHCARDS, ExportFormat.TEXT))
    }

    @Test
    fun `a course exports one numbered file per chapter with something to export`() = runTest {
        courses.addCourse(Course(id = "course", name = "Biologie"))
        val second = chapters.addChapter("course", "Division", position = 2)
        chapters.addChapter("course", "Vide", position = 3)
        val first = chapters.addChapter("course", "Cellule", position = 1)
        flashcards.addFlashcard(first, "Organite ?", "Mitochondrie")
        flashcards.addFlashcard(second, "Combien ?", "Deux")

        val result = export.course("course", TransferKind.FLASHCARDS, ExportFormat.CSV)

        assertEquals("Biologie - flashcards", result?.name)
        assertEquals(listOf("01 - Cellule", "02 - Division"), result?.files?.map { it.name })
        assertEquals("Organite ?;Mitochondrie\r\n", result?.files?.first()?.content)
        assertNull(export.course("course", TransferKind.DEFINITIONS, ExportFormat.CSV))
    }
}
