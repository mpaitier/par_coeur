package com.mpaitier.parcoeur.features.backup.domain.usecases

import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.ImportSummary
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.entities.ImageQuota
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageUsageRepository
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveImageQuotaUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

// Recreates a backup in the account, next to what is already there: nothing
// is replaced or deleted. Everything gets new ids, with its progress (levels,
// exercises, reviews). The courses come back unpublished, like a copy from the
// library; chapters, definitions and flashcards keep their own visibility, which
// only matters once their course is published again.
class ImportBackupUseCase(
    private val years: YearRepository,
    private val courses: CourseRepository,
    private val chapters: ChapterRepository,
    private val definitions: DefinitionRepository,
    private val flashcards: FlashcardRepository,
    private val deadlines: DeadlineRepository,
    private val images: ImageRepository,
    private val imageUsage: ImageUsageRepository,
    private val observeImageQuota: ObserveImageQuotaUseCase,
    private val newId: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(backup: AccountBackup): ImportSummary {
        val imageImport = ImageImport(backup.imageFiles, observeImageQuota().first())

        val yearIds = backup.years.associate { it.id to newId() }
        backup.years.forEach { year -> years.addYear(year.copy(id = yearIds.getValue(year.id))) }

        val courseIds = HashMap<String, String>()
        backup.courses.forEach { course ->
            val id = newId()
            courseIds[course.id] = id
            val yearId = yearIds[course.yearId]
            courses.addCourse(
                course.copy(
                    id = id,
                    isPublic = false,
                    sourceId = "",
                    yearId = yearId.orEmpty(),
                    period = if (yearId == null) 0 else course.period
                )
            )
        }

        val chapterIds = HashMap<String, String>()
        backup.chapters.forEach { chapter ->
            val courseId = courseIds[chapter.courseId] ?: return@forEach
            val id = chapters.addChapter(courseId, chapter.title, chapter.position, isShared = chapter.isShared)
            chapterIds[chapter.id] = id
            // The teachers keep their ids in the copied course, so the chapter stays linked to them
            if (chapter.teacherIds.isNotEmpty()) chapters.setTeachers(id, chapter.teacherIds)
            if (!chapter.isPublic) chapters.setVisibility(id, isPublic = false, isShared = chapter.isShared)
        }

        var definitionCount = 0
        backup.definitions.forEach { definition ->
            val chapterId = chapterIds[definition.chapterId] ?: return@forEach
            val id = definitions.addDefinition(
                chapterId = chapterId,
                term = definition.term,
                content = definition.content,
                isShared = definition.isShared,
                images = definition.images.map { imageImport.restore(it) }
            )
            definitionCount++
            if (!definition.isPublic) definitions.setVisibility(id, isPublic = false, isShared = definition.isShared)
            val dates = definition.practiceDates.sorted()
            if (dates.isEmpty()) {
                if (definition.level != LearningLevel.NOT_STARTED) definitions.updateLevel(id, definition.level)
            } else {
                dates.forEach { date -> definitions.recordExercise(id, definition.level, date) }
            }
        }

        var flashcardCount = 0
        backup.flashcards.forEach { flashcard ->
            val chapterId = chapterIds[flashcard.chapterId] ?: return@forEach
            val id = flashcards.addFlashcard(
                chapterId = chapterId,
                question = flashcard.question,
                answer = flashcard.answer,
                isShared = flashcard.isShared,
                images = flashcard.images.map { imageImport.restore(it) },
                hint = flashcard.hint,
                answerTemplate = flashcard.answerTemplate
            )
            flashcardCount++
            if (!flashcard.isPublic) flashcards.setVisibility(id, isPublic = false, isShared = flashcard.isShared)
            flashcard.reviews.forEach { review -> flashcards.recordReview(id, review.result, review.reviewedAt) }
        }

        var deadlineCount = 0
        backup.deadlines.forEach { deadline ->
            val courseId = courseIds[deadline.courseId] ?: return@forEach
            deadlines.addDeadline(
                courseId = courseId,
                title = deadline.title,
                date = deadline.date,
                chapterIds = deadline.chapterIds.mapNotNull { chapterIds[it] },
                reminderDays = deadline.reminderDays
            )
            deadlineCount++
        }

        return ImportSummary(
            years = backup.years.size,
            courses = courseIds.size,
            chapters = chapterIds.size,
            definitions = definitionCount,
            flashcards = flashcardCount,
            deadlines = deadlineCount,
            uploadedImages = imageImport.uploaded,
            linkedImages = imageImport.linked
        )
    }

    // A link stays a link. A stored image is sent again from its file in the
    // ZIP while the limits of the user allow it; otherwise (JSON only, limit
    // reached, failed upload) it becomes a link to its former address, which
    // keeps working as long as the old file exists.
    private inner class ImageImport(private val files: Map<String, String>, private var quota: ImageQuota) {
        var uploaded = 0
        var linked = 0

        suspend fun restore(image: ElementImage): ElementImage {
            if (image.origin == ImageOrigin.LINK) return image
            val file = files[image.url]
            if (file != null && !quota.isWeekReached && !quota.isStorageFull) {
                val sent = try {
                    images.upload(file)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
                if (sent != null) {
                    quota = ImageQuota(sentThisWeek = quota.sentThisWeek + 1, stored = quota.stored + 1)
                    imageUsage.recordSent(1)
                    uploaded++
                    return sent
                }
            }
            linked++
            return ElementImage(url = image.url, origin = ImageOrigin.LINK)
        }
    }
}
