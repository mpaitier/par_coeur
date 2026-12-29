package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.Mastery
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetReviewStatsUseCaseTest {
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val flashcardRepository = inMemoryFlashcardRepository()
    private val getStats = GetReviewStatsUseCase(chapterRepository, definitionRepository, flashcardRepository)

    @Test
    fun `flashcards learned are those last judged right, the last review is the most recent of all`() = runTest {
        val a = chapterRepository.addChapter("course", "A", position = 1)
        val b = chapterRepository.addChapter("course", "B", position = 2)
        val definitionId = definitionRepository.addDefinition(a, "Mitose", "Division")
        definitionRepository.recordExercise(definitionId, LearningLevel.LEVEL_1_FEW_BLANKS, practicedAt = 50L)
        val right = flashcardRepository.addFlashcard(a, "Q1", "R1")
        val wrongNow = flashcardRepository.addFlashcard(a, "Q2", "R2")
        flashcardRepository.addFlashcard(a, "Q3", "R3")
        flashcardRepository.addFlashcard(b, "Q4", "R4")
        flashcardRepository.recordReview(right, FlashcardResult.RIGHT, reviewedAt = 10L)
        flashcardRepository.recordReview(wrongNow, FlashcardResult.RIGHT, reviewedAt = 20L)
        flashcardRepository.recordReview(wrongNow, FlashcardResult.WRONG, reviewedAt = 30L)

        val byChapter = getStats.byChapter().first()

        // The definition is between two levels: it counts as almost
        val counts = FlashcardStatus.entries.associateWith { 1 } - FlashcardStatus.HINT
        assertEquals(ReviewStats(LearningProgress(learned = 1, total = 3), 50L, Mastery(counts)), byChapter[a])
        assertNull(byChapter.getValue(b).lastReviewedAt)
        assertEquals(
            ReviewStats(
                flashcards = LearningProgress(learned = 1, total = 4),
                lastReviewedAt = 50L,
                mastery = Mastery(counts + (FlashcardStatus.NEW to 2)),
                learnedChapters = LearningProgress(learned = 0, total = 2)
            ),
            getStats.byCourse().first()["course"]
        )
    }

    @Test
    fun `a course counts its learned chapters, the empty ones left out`() = runTest {
        val learned = chapterRepository.addChapter("course", "A", position = 1)
        val started = chapterRepository.addChapter("course", "B", position = 2)
        chapterRepository.addChapter("course", "Vide", position = 3)
        val right = flashcardRepository.addFlashcard(learned, "Q1", "R1")
        flashcardRepository.recordReview(right, FlashcardResult.RIGHT, reviewedAt = 10L)
        flashcardRepository.addFlashcard(started, "Q2", "R2")

        val stats = getStats.byCourse().first().getValue("course")

        assertEquals(LearningProgress(learned = 1, total = 2), stats.learnedChapters)
        assertEquals(true, getStats.byChapter().first().getValue(learned).mastery.isAllLearned)
    }
}
