package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsChapterLearnedUseCaseTest {
    private val definitions = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val flashcards = inMemoryFlashcardRepository()
    private val isChapterLearned = IsChapterLearnedUseCase(definitions, flashcards)

    @Test
    fun `both the definitions and the flashcards have to be learned`() = runTest {
        val definition = definitions.addDefinition("chapter", "Mitose", "Division")
        val flashcard = flashcards.addFlashcard("chapter", "Q", "R")
        // Another chapter does not count
        definitions.addDefinition("other", "Noyau", "ADN")

        definitions.updateLevel(definition, LearningLevel.LEVEL_4)
        assertFalse(isChapterLearned("chapter"))

        flashcards.recordReview(flashcard, FlashcardResult.HINT, reviewedAt = 10L)
        assertFalse(isChapterLearned("chapter"))

        flashcards.recordReview(flashcard, FlashcardResult.RIGHT, reviewedAt = 20L)
        assertTrue(isChapterLearned("chapter"))
    }

    @Test
    fun `a chapter with definitions only can be learned, an empty one cannot`() = runTest {
        val definition = definitions.addDefinition("chapter", "Mitose", "Division")
        definitions.updateLevel(definition, LearningLevel.LEVEL_4)

        assertTrue(isChapterLearned("chapter"))
        assertFalse(isChapterLearned("empty"))
    }
}
