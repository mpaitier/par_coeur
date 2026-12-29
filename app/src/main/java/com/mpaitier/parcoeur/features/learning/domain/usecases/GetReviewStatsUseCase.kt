package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.Mastery
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.features.learning.domain.entities.masteryState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Flashcards learned, last review and how well everything is known, by chapter or by course. Chapters or
// courses with neither definition nor flashcard are absent from the map.
class GetReviewStatsUseCase(
    private val chapterRepository: ChapterRepository,
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository
) {
    fun byChapter(): Flow<Map<String, ReviewStats>> = combine(
        definitionRepository.getAllDefinitions(),
        flashcardRepository.getAllFlashcards()
    ) { definitions, flashcards ->
        build(definitions, flashcards) { chapterId -> chapterId }
    }

    fun byCourse(): Flow<Map<String, ReviewStats>> = combine(
        chapterRepository.getAllChapters(),
        definitionRepository.getAllDefinitions(),
        flashcardRepository.getAllFlashcards()
    ) { chapters, definitions, flashcards ->
        val courseOfChapter = chapters.associate { it.id to it.courseId }
        // An empty chapter is absent: it would keep the course from being complete
        val chaptersByCourse = build(definitions, flashcards) { chapterId -> chapterId }
            .entries.groupBy({ courseOfChapter[it.key] }, { it.value.mastery })
        build(definitions, flashcards) { chapterId -> courseOfChapter[chapterId] }
            .mapValues { (courseId, stats) ->
                val masteries = chaptersByCourse[courseId].orEmpty()
                stats.copy(
                    learnedChapters = LearningProgress(
                        learned = masteries.count { it.isAllLearned },
                        total = masteries.size
                    )
                )
            }
    }

    // keyOf gives where an item counts from its chapter, null to leave it out
    private fun build(
        definitions: List<Definition>,
        flashcards: List<Flashcard>,
        keyOf: (chapterId: String) -> String?
    ): Map<String, ReviewStats> {
        val definitionsByKey = definitions.groupBy { keyOf(it.chapterId) }
        val flashcardsByKey = flashcards.groupBy { keyOf(it.chapterId) }
        val keys = (definitionsByKey.keys + flashcardsByKey.keys).filterNotNull()
        return keys.associateWith { key ->
            val keyFlashcards = flashcardsByKey[key].orEmpty()
            val keyDefinitions = definitionsByKey[key].orEmpty()
            val dates = keyDefinitions.mapNotNull { it.lastPracticedAt } +
                keyFlashcards.mapNotNull { it.lastReviewedAt }
            val states = keyDefinitions.map { it.level.masteryState } + keyFlashcards.map { it.status }
            ReviewStats(
                flashcards = LearningProgress(
                    learned = keyFlashcards.count { it.status == FlashcardStatus.RIGHT },
                    total = keyFlashcards.size
                ),
                lastReviewedAt = dates.maxOrNull(),
                mastery = Mastery(states.groupingBy { it }.eachCount())
            )
        }
    }
}
