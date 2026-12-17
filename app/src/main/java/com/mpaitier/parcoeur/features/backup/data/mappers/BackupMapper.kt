package com.mpaitier.parcoeur.features.backup.data.mappers

import com.mpaitier.parcoeur.features.backup.data.models.BackupChapterModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupCourseModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupDeadlineModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupDefinitionModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupFlashcardModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupImageModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupProfileModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupReviewModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupTeacherModel
import com.mpaitier.parcoeur.features.backup.data.models.BackupYearModel
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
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

// imageFiles: path in the ZIP of each stored image, by url; empty for a JSON alone
fun AccountBackup.toModel(imageFiles: Map<String, String> = emptyMap()): BackupModel {
    fun image(image: ElementImage) = BackupImageModel(image.url, image.origin.name, imageFiles[image.url].orEmpty())
    return BackupModel(
        exportedAt = exportedAt,
        profile = BackupProfileModel(username, school, promo),
        years = years.map {
            BackupYearModel(it.id, it.level.name, it.naming.name, it.color, it.periodType.name, it.createdAt)
        },
        courses = courses.map { course ->
            BackupCourseModel(
                id = course.id,
                name = course.name,
                color = course.color,
                numberedChapters = course.numberedChapters,
                chapterSortOrder = course.chapterSortOrder.name,
                teachers = course.teachers.map { BackupTeacherModel(it.id, it.name) },
                isPublic = course.isPublic,
                yearId = course.yearId,
                period = course.period
            )
        },
        chapters = chapters.map { chapter ->
            BackupChapterModel(
                id = chapter.id,
                courseId = chapter.courseId,
                title = chapter.title,
                position = chapter.position,
                createdAt = chapter.createdAt,
                teacherIds = chapter.teacherIds,
                isPublic = chapter.isPublic,
                isShared = chapter.isShared
            )
        },
        definitions = definitions.map { definition ->
            BackupDefinitionModel(
                id = definition.id,
                chapterId = definition.chapterId,
                term = definition.term,
                content = definition.content,
                level = definition.level.name,
                practiceDates = definition.practiceDates,
                isPublic = definition.isPublic,
                isShared = definition.isShared,
                images = definition.images.map(::image)
            )
        },
        flashcards = flashcards.map { flashcard ->
            BackupFlashcardModel(
                id = flashcard.id,
                chapterId = flashcard.chapterId,
                question = flashcard.question,
                answer = flashcard.answer,
                reviews = flashcard.reviews.map { BackupReviewModel(it.result.name, it.reviewedAt) },
                isPublic = flashcard.isPublic,
                isShared = flashcard.isShared,
                createdAt = flashcard.createdAt,
                images = flashcard.images.map(::image),
                hint = flashcard.hint,
                answerTemplate = flashcard.answerTemplate
            )
        },
        deadlines = deadlines.map {
            BackupDeadlineModel(it.id, it.courseId, it.title, it.date.toString(), it.chapterIds, it.reminderDays)
        }
    )
}

// fileUris: address on the phone of the files extracted from the ZIP, by path
// in the ZIP. A value that this version does not know takes its default.
fun BackupModel.toBackup(fileUris: Map<String, String> = emptyMap()): AccountBackup {
    val imageFiles = HashMap<String, String>()

    fun image(model: BackupImageModel): ElementImage {
        fileUris[model.file]?.let { imageFiles[model.url] = it }
        return ElementImage(url = model.url, origin = enumOr(model.origin, ImageOrigin.LINK))
    }

    return AccountBackup(
        exportedAt = exportedAt,
        username = profile.username,
        school = profile.school,
        promo = profile.promo,
        years = years.map {
            StudyYear(
                id = it.id,
                level = enumOr(it.level, StudyLevel.FIRST),
                naming = enumOr(it.naming, LevelNaming.DEGREE),
                color = it.color.takeIf { color -> color != 0 } ?: StudyYear.DEFAULT_COLOR,
                periodType = enumOr(it.periodType, PeriodType.SEMESTER),
                createdAt = it.createdAt
            )
        },
        courses = courses.map {
            Course(
                id = it.id,
                name = it.name,
                color = it.color.takeIf { color -> color != 0 } ?: Course.DEFAULT_COLOR,
                numberedChapters = it.numberedChapters,
                chapterSortOrder = enumOr(it.chapterSortOrder, ChapterSortOrder.CREATION),
                teachers = it.teachers.map { teacher -> Teacher(teacher.id, teacher.name) },
                isPublic = it.isPublic,
                yearId = it.yearId,
                period = it.period
            )
        },
        chapters = chapters.map {
            Chapter(it.id, it.courseId, it.title, it.position, it.createdAt, it.teacherIds, it.isPublic, it.isShared)
        },
        definitions = definitions.map {
            Definition(
                id = it.id,
                chapterId = it.chapterId,
                term = it.term,
                content = it.content,
                level = enumOr(it.level, LearningLevel.NOT_STARTED),
                practiceDates = it.practiceDates,
                isPublic = it.isPublic,
                isShared = it.isShared,
                images = it.images.map(::image)
            )
        },
        flashcards = flashcards.map {
            Flashcard(
                id = it.id,
                chapterId = it.chapterId,
                question = it.question,
                answer = it.answer,
                reviews = it.reviews.mapNotNull { review ->
                    enumOrNull<FlashcardResult>(review.result)?.let { result ->
                        FlashcardReview(result, review.reviewedAt)
                    }
                },
                isPublic = it.isPublic,
                isShared = it.isShared,
                createdAt = it.createdAt,
                images = it.images.map(::image),
                hint = it.hint,
                answerTemplate = it.answerTemplate
            )
        },
        deadlines = deadlines.mapNotNull {
            val date = runCatching { LocalDate.parse(it.date) }.getOrNull() ?: return@mapNotNull null
            Deadline(
                id = it.id,
                courseId = it.courseId,
                title = it.title,
                date = date,
                chapterIds = it.chapterIds,
                reminderDays = it.reminderDays.ifEmpty { Deadline.DEFAULT_REMINDER_DAYS }
            )
        },
        imageFiles = imageFiles
    )
}

private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? = enumValues<T>().firstOrNull { it.name == name }

private inline fun <reified T : Enum<T>> enumOr(name: String, default: T): T = enumOrNull<T>(name) ?: default
