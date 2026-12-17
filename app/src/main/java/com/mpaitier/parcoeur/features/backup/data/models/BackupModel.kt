package com.mpaitier.parcoeur.features.backup.data.models

import kotlinx.serialization.Serializable

// The JSON file of a backup. Readable on its own, and stable: a new field
// always gets a default value so that older files can still be imported.
// The enums are saved by name, the dates as epoch milliseconds, except the
// date of a deadline ("2027-01-15").
@Serializable
data class BackupModel(
    val app: String = BACKUP_APP,
    val version: Int = BACKUP_VERSION,
    val exportedAt: Long = 0L,
    val profile: BackupProfileModel = BackupProfileModel(),
    val years: List<BackupYearModel> = emptyList(),
    val courses: List<BackupCourseModel> = emptyList(),
    val chapters: List<BackupChapterModel> = emptyList(),
    val definitions: List<BackupDefinitionModel> = emptyList(),
    val flashcards: List<BackupFlashcardModel> = emptyList(),
    val deadlines: List<BackupDeadlineModel> = emptyList()
)

const val BACKUP_APP = "par-coeur"
const val BACKUP_VERSION = 1

@Serializable
data class BackupProfileModel(val username: String = "", val school: String = "", val promo: String = "")

@Serializable
data class BackupYearModel(
    val id: String,
    val level: String,
    val naming: String = "",
    val color: Int = 0,
    val periodType: String = "",
    val createdAt: Long = 0L
)

@Serializable
data class BackupTeacherModel(val id: String, val name: String)

@Serializable
data class BackupCourseModel(
    val id: String,
    val name: String,
    val color: Int = 0,
    val numberedChapters: Boolean = false,
    val chapterSortOrder: String = "",
    val teachers: List<BackupTeacherModel> = emptyList(),
    val isPublic: Boolean = false,
    val yearId: String = "",
    val period: Int = 0
)

@Serializable
data class BackupChapterModel(
    val id: String,
    val courseId: String,
    val title: String,
    val position: Int = 0,
    val createdAt: Long = 0L,
    val teacherIds: List<String> = emptyList(),
    val isPublic: Boolean = true,
    val isShared: Boolean = false
)

// file: path of the image in the ZIP ("images/3.jpg"), empty in a JSON alone
// or for a link
@Serializable
data class BackupImageModel(val url: String, val origin: String = "", val file: String = "")

@Serializable
data class BackupDefinitionModel(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: String = "",
    val practiceDates: List<Long> = emptyList(),
    val isPublic: Boolean = true,
    val isShared: Boolean = false,
    val images: List<BackupImageModel> = emptyList()
)

@Serializable
data class BackupReviewModel(val result: String, val reviewedAt: Long)

@Serializable
data class BackupFlashcardModel(
    val id: String,
    val chapterId: String,
    val question: String,
    val answer: String,
    val reviews: List<BackupReviewModel> = emptyList(),
    val isPublic: Boolean = true,
    val isShared: Boolean = false,
    val createdAt: Long = 0L,
    val images: List<BackupImageModel> = emptyList(),
    val hint: String = "",
    val answerTemplate: String = ""
)

@Serializable
data class BackupDeadlineModel(
    val id: String,
    val courseId: String,
    val title: String,
    val date: String,
    val chapterIds: List<String> = emptyList(),
    val reminderDays: List<Int> = emptyList()
)
