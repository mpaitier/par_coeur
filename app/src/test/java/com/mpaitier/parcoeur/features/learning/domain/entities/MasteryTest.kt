package com.mpaitier.parcoeur.features.learning.domain.entities

import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryTest {
    @Test
    fun `everything is learned only without anything else, and not when empty`() {
        assertTrue(Mastery(mapOf(FlashcardStatus.RIGHT to 17)).isAllLearned)
        assertFalse(Mastery(mapOf(FlashcardStatus.RIGHT to 16, FlashcardStatus.HINT to 1)).isAllLearned)
        assertFalse(Mastery(mapOf(FlashcardStatus.NEW to 3)).isAllLearned)
        assertFalse(Mastery.EMPTY.isAllLearned)
    }

    @Test
    fun `a definition is learned at its last level, and almost between the first and the last`() {
        assertEquals(FlashcardStatus.NEW, LearningLevel.NOT_STARTED.masteryState)
        assertEquals(FlashcardStatus.ALMOST, LearningLevel.LEVEL_1_FEW_BLANKS.masteryState)
        assertEquals(FlashcardStatus.ALMOST, LearningLevel.LEVEL_3_MANY_BLANKS.masteryState)
        assertEquals(FlashcardStatus.RIGHT, LearningLevel.LEVEL_4.masteryState)
    }
}
