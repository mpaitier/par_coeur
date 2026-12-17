package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.domain.usecases.CopyImagesUseCase
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

// Copies a shared course with its public chapters, definitions, flashcards and images into the
// courses of the user. The copy is private, independent of the original,
// and starts with no progress. Every copied item keeps the id of its original
// (sourceId), so the library shows it as already added. The copy goes into the
// year and period chosen by the user, under the name they typed (the original
// one when blank). Returns the id of the new course.
class CopyCourseUseCase(
    private val libraryRepository: LibraryRepository,
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository,
    private val copyImages: CopyImagesUseCase
) {
    suspend operator fun invoke(
        courseId: String,
        place: YearPlace = YearPlace.UNPLACED,
        name: String? = null
    ): Result<String> {
        val source = libraryRepository.getCourse(courseId).getOrElse { return Result.failure(it) }
        return try {
            val newCourseId = UUID.randomUUID().toString()
            courseRepository.addCourse(
                Course(
                    id = newCourseId,
                    name = copyName(name, source.name),
                    color = source.color,
                    numberedChapters = source.numberedChapters,
                    chapterSortOrder = source.chapterSortOrder,
                    // Same ids: the chapters keep pointing to their teachers
                    teachers = source.teachers,
                    sourceId = source.id,
                    yearId = place.yearId,
                    period = place.period
                )
            )
            source.chapters.sortedBy { it.position }.forEach { chapter ->
                val chapterId = chapterRepository.addChapter(
                    courseId = newCourseId,
                    title = chapter.title,
                    position = chapter.position,
                    sourceId = chapter.id
                )
                if (chapter.teacherIds.isNotEmpty()) chapterRepository.setTeachers(chapterId, chapter.teacherIds)
                chapter.definitions.forEach {
                    definitionRepository.addDefinition(
                        chapterId = chapterId,
                        term = it.term,
                        content = it.content,
                        sourceId = it.id,
                        images = copyImages(it.images)
                    )
                }
                chapter.flashcards.forEach {
                    flashcardRepository.addFlashcard(
                        chapterId = chapterId,
                        question = it.question,
                        answer = it.answer,
                        sourceId = it.id,
                        images = copyImages(it.images),
                        hint = it.hint,
                        answerTemplate = it.answerTemplate
                    )
                }
            }
            Result.success(newCourseId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
