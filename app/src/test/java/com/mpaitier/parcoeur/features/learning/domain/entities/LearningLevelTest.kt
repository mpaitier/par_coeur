package com.mpaitier.parcoeur.features.learning.domain.entities

import org.junit.Assert.assertEquals
import org.junit.Test

class LearningLevelTest {
    @Test
    fun knownDefinitionMovesUp() {
        assertEquals(LearningLevel.FAMILIAR, LearningLevel.NEW.afterReview(known = true))
        assertEquals(LearningLevel.FAMILIAR, LearningLevel.LEARNING.afterReview(known = true))
        assertEquals(LearningLevel.LEARNED, LearningLevel.FAMILIAR.afterReview(known = true))
        assertEquals(LearningLevel.LEARNED, LearningLevel.LEARNED.afterReview(known = true))
    }

    @Test
    fun forgottenDefinitionGoesBackToLearning() {
        LearningLevel.entries.forEach { level ->
            assertEquals(LearningLevel.LEARNING, level.afterReview(known = false))
        }
    }
}
