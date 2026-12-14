package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.transfer.domain.entities.CourseExport
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFile
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFormat
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import kotlinx.coroutines.flow.first

// Lists the definitions (term, text) or the flashcards (question, answer) of a
// chapter or a course, in the order of the app. The images and the progress
// stay out. The names of the files are in French, like the app.
class BuildTermExportUseCase(
    private val courses: CourseRepository,
    private val chapters: ChapterRepository,
    private val definitions: DefinitionRepository,
    private val flashcards: FlashcardRepository,
    private val format: FormatTermListUseCase = FormatTermListUseCase()
) {
    // null when the chapter has nothing of this kind
    suspend fun chapter(chapterId: String, kind: TransferKind, exportFormat: ExportFormat): ExportFile? {
        val chapter = chapters.getChapter(chapterId).first() ?: return null
        val entries = entriesByChapter(kind)[chapterId].orEmpty()
        if (entries.isEmpty()) return null
        return ExportFile(
            name = "${chapter.title} - ${kindLabel(kind)}",
            extension = exportFormat.extension,
            content = format(entries, exportFormat)
        )
    }

    // One file per chapter, numbered in the order of the course ("02 - Limites");
    // null when no chapter has anything of this kind
    suspend fun course(courseId: String, kind: TransferKind, exportFormat: ExportFormat): CourseExport? {
        val course = courses.getCourseById(courseId).first() ?: return null
        val entries = entriesByChapter(kind)
        val files = chapters.getChapters(courseId).first()
            .sortedBy { it.position }
            .mapIndexedNotNull { index, chapter ->
                val list = entries[chapter.id].orEmpty()
                if (list.isEmpty()) return@mapIndexedNotNull null
                ExportFile(
                    name = "${(index + 1).toString().padStart(2, '0')} - ${chapter.title}",
                    extension = exportFormat.extension,
                    content = format(list, exportFormat)
                )
            }
        if (files.isEmpty()) return null
        return CourseExport(name = "${course.name} - ${kindLabel(kind)}", files = files)
    }

    private suspend fun entriesByChapter(kind: TransferKind): Map<String, List<TermEntry>> = when (kind) {
        TransferKind.DEFINITIONS -> definitions.getAllDefinitions().first().groupBy(
            keySelector = { it.chapterId },
            valueTransform = { TermEntry(term = it.term, content = it.content) }
        )

        TransferKind.FLASHCARDS -> flashcards.getAllFlashcards().first().groupBy(
            keySelector = { it.chapterId },
            valueTransform = { TermEntry(term = it.question, content = it.answer) }
        )
    }

    private fun kindLabel(kind: TransferKind): String = when (kind) {
        TransferKind.DEFINITIONS -> "définitions"
        TransferKind.FLASHCARDS -> "flashcards"
    }
}
