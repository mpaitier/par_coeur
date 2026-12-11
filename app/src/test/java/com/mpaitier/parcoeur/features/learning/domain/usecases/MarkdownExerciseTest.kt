package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.ExercisePart
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// The Markdown of a definition plays no part in the exercises
class MarkdownExerciseTest {
    private val content =
        "La **mitochondrie** produit l’_énergie_ de la cellule :\n- respiration\n- [ ] fermentation"
    private val plain = "La mitochondrie produit l’énergie de la cellule :\n\nrespiration\nfermentation"

    @Test
    fun `the blanks are made in the plain text`() {
        val definition = Definition(
            id = "d",
            chapterId = "c",
            term = "Mitochondrie",
            content = content,
            level = LearningLevel.LEVEL_1_MANY_BLANKS
        )
        val exercise = BuildExerciseUseCase(Random(seed = 1))(definition)

        val rebuilt = exercise.parts.joinToString("") {
            when (it) {
                is ExercisePart.Text -> it.text
                is ExercisePart.Blank -> it.answer
            }
        }
        assertEquals(plain, rebuilt)
        assertTrue(exercise.blanks.none { blank -> blank.answer.any { it in "*_[]-" } })
    }

    @Test
    fun `a blank page is compared without the markdown on both sides`() {
        val check = CheckExerciseUseCase()

        assertTrue(check.checkBlankPage(content, plain).isExact)
        assertTrue(check.checkBlankPage(content, content).isExact)
    }
}
