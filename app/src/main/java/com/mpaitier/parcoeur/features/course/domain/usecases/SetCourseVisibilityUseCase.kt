package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.definition.domain.usecases.shareDefinitions
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.shareFlashcards
import kotlinx.coroutines.flow.first

// Making a course public shares its chapters, definitions and flashcards, except the
// private ones. Making it private takes everything out of the library,
// but each item keeps its own choice for next time.
class SetCourseVisibilityUseCase(
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository
) {
    suspend operator fun invoke(courseId: String, isPublic: Boolean) {
        courseRepository.setVisibility(courseId, isPublic)
        chapterRepository.getChapters(courseId).first().forEach { chapter ->
            val chapterShared = isPublic && chapter.isPublic
            if (chapterShared != chapter.isShared) {
                chapterRepository.setVisibility(chapter.id, chapter.isPublic, chapterShared)
            }
            definitionRepository.shareDefinitions(chapter.id, chapterShared)
            flashcardRepository.shareFlashcards(chapter.id, chapterShared)
        }
    }
}
