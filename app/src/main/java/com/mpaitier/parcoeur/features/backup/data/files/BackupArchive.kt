package com.mpaitier.parcoeur.features.backup.data.files

import com.mpaitier.parcoeur.features.backup.data.mappers.toModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupModel
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.serialization.json.Json

// Name of the JSON inside the ZIP, read again by an import
const val BACKUP_JSON_NAME = "par-coeur.json"
private const val IMAGES_FOLDER = "images"
private const val MAX_NAME_LENGTH = 60

val backupJson = Json {
    prettyPrint = true
    encodeDefaults = true
    ignoreUnknownKeys = true
}

// One file of the ZIP: a text written as is, or a stored image to download
sealed interface ArchiveEntry {
    val path: String

    data class Text(override val path: String, val content: String) : ArchiveEntry

    data class Image(override val path: String, val url: String) : ArchiveEntry
}

// Content of the ZIP, without touching the network or the disk:
//   par-coeur.json                        everything, to import again
//   L1 · S1/Maths/01 - Limites - définitions.md
//   L1 · S1/Maths/01 - Limites - flashcards.md
//   L1 · S1/Maths/échéances.md
//   images/1.jpg                          the images sent to Firebase
// A year and period ("L1 · S1") is a folder, a course is a folder inside it,
// and a chapter is one file per type of data. The texts are in French like
// the app.
fun buildArchive(backup: AccountBackup, folders: BackupFolderNames): List<ArchiveEntry> {
    val imagePaths = LinkedHashMap<String, String>()
    (backup.definitions.flatMap { it.images } + backup.flashcards.flatMap { it.images })
        .filter { it.origin != ImageOrigin.LINK }
        .forEach { image -> imagePaths.getOrPut(image.url) { "$IMAGES_FOLDER/${imagePaths.size + 1}.jpg" } }

    val entries = mutableListOf<ArchiveEntry>()
    val json = backupJson.encodeToString(BackupModel.serializer(), backup.toModel(imagePaths))
    entries += ArchiveEntry.Text(BACKUP_JSON_NAME, json)

    val chaptersByCourse = backup.chapters.groupBy { it.courseId }
    val definitionsByChapter = backup.definitions.groupBy { it.chapterId }
    val flashcardsByChapter = backup.flashcards.groupBy { it.chapterId }
    val deadlinesByCourse = backup.deadlines.groupBy { it.courseId }
    val placeNames = UniqueNames()
    val courseNames = HashMap<String, UniqueNames>()

    backup.courses.forEach { course ->
        val place = folders.places[course.yearId to course.period]?.takeIf { course.yearId.isNotEmpty() }
        val placeFolder = placeNames.folder(place ?: folders.unplaced)
        val courseFolder = "$placeFolder/" + courseNames.getOrPut(placeFolder) { UniqueNames() }.name(course.name)
        val fileNames = UniqueNames()

        chaptersByCourse[course.id].orEmpty().sortedBy { it.position }.forEachIndexed { index, chapter ->
            val prefix = "%02d - %s".format(index + 1, chapter.title)
            val definitions = definitionsByChapter[chapter.id].orEmpty()
            if (definitions.isNotEmpty()) {
                val path = "$courseFolder/" + fileNames.name("$prefix - définitions", ".md")
                entries += ArchiveEntry.Text(path, definitionsMarkdown(course, chapter, definitions, imagePaths))
            }
            val flashcards = flashcardsByChapter[chapter.id].orEmpty()
            if (flashcards.isNotEmpty()) {
                val path = "$courseFolder/" + fileNames.name("$prefix - flashcards", ".md")
                entries += ArchiveEntry.Text(path, flashcardsMarkdown(course, chapter, flashcards, imagePaths))
            }
        }

        val deadlines = deadlinesByCourse[course.id].orEmpty().sortedBy { it.date }
        if (deadlines.isNotEmpty()) {
            val titles = backup.chapters.associate { it.id to it.title }
            val text = buildString {
                appendLine("# ${course.name} : échéances")
                deadlines.forEach { deadline ->
                    appendLine()
                    appendLine("- ${deadline.date} : ${deadline.title}")
                    deadline.chapterIds.mapNotNull { titles[it] }.forEach { appendLine("  - $it") }
                }
            }
            entries += ArchiveEntry.Text("$courseFolder/" + fileNames.name("échéances", ".md"), text)
        }
    }

    imagePaths.forEach { (url, path) -> entries += ArchiveEntry.Image(path, url) }
    return entries
}

// The files of a chapter are two folders deep: the images are two levels up
private fun imageMarkdown(images: List<ElementImage>, paths: Map<String, String>): String =
    images.joinToString("\n") { image -> "![](${paths[image.url]?.let { "../../$it" } ?: image.url})" }

private fun definitionsMarkdown(
    course: Course,
    chapter: Chapter,
    definitions: List<Definition>,
    imagePaths: Map<String, String>
): String = buildString {
    appendLine("# ${course.name} : ${chapter.title}")
    definitions.forEach { definition ->
        appendLine()
        appendLine("## ${definition.term}")
        appendLine()
        appendLine(definition.content.trim())
        if (definition.images.isNotEmpty()) {
            appendLine()
            appendLine(imageMarkdown(definition.images, imagePaths))
        }
        appendLine()
        val practiced = definition.lastPracticedAt?.let { ", dernier exercice le ${day(it)}" }.orEmpty()
        appendLine("_Niveau ${definition.level.completedLevels}/4${practiced}_")
    }
}

private fun flashcardsMarkdown(
    course: Course,
    chapter: Chapter,
    flashcards: List<Flashcard>,
    imagePaths: Map<String, String>
): String = buildString {
    appendLine("# ${course.name} : ${chapter.title}")
    flashcards.forEach { flashcard ->
        appendLine()
        appendLine("## ${flashcard.question.trim()}")
        appendLine()
        appendLine(flashcard.answer.trim())
        if (flashcard.images.isNotEmpty()) {
            appendLine()
            appendLine(imageMarkdown(flashcard.images, imagePaths))
        }
        flashcard.reviews.lastOrNull()?.let { review ->
            appendLine()
            appendLine("_Dernière révision le ${day(review.reviewedAt)} : ${resultLabel(review.result.name)}_")
        }
    }
}

private fun resultLabel(result: String): String = when (result) {
    "RIGHT" -> "su"
    "HINT" -> "su avec l’indice"
    "ALMOST" -> "presque"
    else -> "à revoir"
}

private fun day(millis: Long): String =
    DateTimeFormatter.ISO_LOCAL_DATE.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

// Names valid on Windows, macOS and Android, different among the files of one folder
private class UniqueNames {
    private val used = HashSet<String>()
    private val folders = HashMap<String, String>()

    // The same label always gives the same folder
    fun folder(label: String): String = folders.getOrPut(label) { name(label) }

    fun name(label: String, extension: String = ""): String {
        val base = safeFileName(label)
        var candidate = base + extension
        var number = 2
        while (!used.add(candidate.lowercase())) candidate = "$base (${number++})$extension"
        return candidate
    }
}

internal fun safeFileName(label: String): String = label
    .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
    .trim()
    .take(MAX_NAME_LENGTH)
    .trimEnd('.', ' ')
    .ifEmpty { "Sans titre" }
