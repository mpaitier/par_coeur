package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Which library items the user already copied. Deleting the copy makes the
// item addable again.
class ObserveAddedSourcesUseCase(
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository
) {
    operator fun invoke(): Flow<AddedSources> = combine(
        courseRepository.getCourses(),
        chapterRepository.getAllChapters(),
        definitionRepository.getAllDefinitions(),
        flashcardRepository.getAllFlashcards()
    ) { courses, chapters, definitions, flashcards ->
        AddedSources(
            courseIds = courses.sourceIds { it.sourceId },
            chapterIds = chapters.sourceIds { it.sourceId },
            definitionIds = definitions.sourceIds { it.sourceId },
            flashcardIds = flashcards.sourceIds { it.sourceId }
        )
    }
}

private fun <T> List<T>.sourceIds(sourceId: (T) -> String): Set<String> =
    mapNotNullTo(mutableSetOf<String>()) { item -> sourceId(item).takeIf { it.isNotEmpty() } }
