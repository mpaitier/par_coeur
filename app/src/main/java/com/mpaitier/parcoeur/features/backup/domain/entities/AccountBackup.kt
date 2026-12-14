package com.mpaitier.parcoeur.features.backup.domain.entities

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear

// Everything the user wrote, at one moment: what an export saves and an
// import recreates. The profile is only kept for information.
//
// imageFiles is only filled when a ZIP is read: for the url of a stored
// image, the address of its file extracted on the phone, to send it again.
data class AccountBackup(
    val exportedAt: Long,
    val username: String,
    val school: String,
    val promo: String,
    val years: List<StudyYear>,
    val courses: List<Course>,
    val chapters: List<Chapter>,
    val definitions: List<Definition>,
    val flashcards: List<Flashcard>,
    val deadlines: List<Deadline>,
    val imageFiles: Map<String, String> = emptyMap()
)

// What an import added. The stored images of the backup are sent again
// (uploadedImages) while the limit allows it, the others are kept as links
// to their former address (linkedImages).
data class ImportSummary(
    val years: Int,
    val courses: Int,
    val chapters: Int,
    val definitions: Int,
    val flashcards: Int,
    val deadlines: Int,
    val uploadedImages: Int,
    val linkedImages: Int
)

enum class BackupFormat {
    // Every piece of data, to import again
    JSON,

    // The same JSON, plus a folder per year and period, course and chapter with
    // readable files and the imported images
    ZIP
}

// Names of the folders of the ZIP: one per year and period ("L1 · S1"), and
// one for the courses without a year. Computed by the screen, which knows the labels.
data class BackupFolderNames(val places: Map<Pair<String, Int>, String>, val unplaced: String)

enum class BackupError {
    // Not a file of the app, or a damaged one
    NOT_A_BACKUP,

    // Made by a newer version of the app: update it first
    NEWER_VERSION,

    // The file could not be written or read on the phone
    FILE,

    // An image of the ZIP could not be downloaded
    NETWORK
}

class BackupException(val error: BackupError, cause: Throwable? = null) : Exception(error.name, cause)
