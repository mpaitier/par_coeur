package com.mpaitier.parcoeur.features.learning.domain.entities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningLevelTest {
    @Test
    fun `steps follow each other up to the blank page`() {
        assertEquals(LearningLevel.LEVEL_1_FEW_BLANKS, LearningLevel.NOT_STARTED.next())
        assertEquals(LearningLevel.LEVEL_2_FEW_BLANKS, LearningLevel.LEVEL_1_MANY_BLANKS.next())
        assertEquals(LearningLevel.LEVEL_4, LearningLevel.LEVEL_3_MANY_BLANKS.next())
        assertNull(LearningLevel.LEVEL_4.next())
    }

    @Test
    fun `a level is complete once passed with many blanks`() {
        assertEquals(0, LearningLevel.LEVEL_1_FEW_BLANKS.completedLevels)
        assertTrue(LearningLevel.LEVEL_1_FEW_BLANKS.isHalfway)
        assertEquals(1, LearningLevel.LEVEL_1_MANY_BLANKS.completedLevels)
        assertFalse(LearningLevel.LEVEL_1_MANY_BLANKS.isHalfway)
        assertEquals(LearningLevel.LEVEL_COUNT, LearningLevel.LEVEL_4.completedLevels)
    }

    @Test
    fun `a passed exercise moves up, a failed one keeps the step`() {
        assertEquals(LearningLevel.LEVEL_2_FEW_BLANKS, LearningLevel.LEVEL_1_MANY_BLANKS.afterExercise(passed = true))
        assertEquals(LearningLevel.LEVEL_1_MANY_BLANKS, LearningLevel.LEVEL_1_MANY_BLANKS.afterExercise(passed = false))
        assertEquals(LearningLevel.LEVEL_4, LearningLevel.LEVEL_4.afterExercise(passed = true))
    }

    @Test
    fun `only the last step counts as learned`() {
        assertEquals(listOf(LearningLevel.LEVEL_4), LearningLevel.entries.filter { it.isLearned })
    }
}
