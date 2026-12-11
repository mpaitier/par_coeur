package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.Exercise
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.ExercisePart
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.math.roundToInt
import kotlin.random.Random

// Builds the exercise of the next step of a definition. Once the definition is learned,
// the blank page is offered again as training. The blanks are made in the plain text:
// the Markdown of the definition plays no part in the exercises.
class BuildExerciseUseCase(private val random: Random = Random.Default) {
    operator fun invoke(definition: Definition): Exercise {
        val target = definition.level.next() ?: LearningLevel.LEVEL_4
        val kind = exerciseKind(target)
        val parts = if (kind == ExerciseKind.BLANK_PAGE) {
            emptyList()
        } else {
            clozeParts(markdownToPlainText(definition.content), manyBlanks = !target.isHalfway)
        }
        val blanks = parts.filterIsInstance<ExercisePart.Blank>()
        return Exercise(
            definitionId = definition.id,
            term = definition.term,
            content = definition.content,
            targetLevel = target,
            kind = kind,
            parts = parts,
            choices = if (kind == ExerciseKind.PLACE_WORDS) blanks.map { it.answer }.shuffled(random) else emptyList(),
            images = definition.images
        )
    }

    // Few blanks: a quarter of the important words. Many blanks: half of them.
    private fun clozeParts(content: String, manyBlanks: Boolean): List<ExercisePart> {
        val tokens = tokenize(content)
        val wordIndexes = tokens.indices.filter { tokens[it].isWord }
        // A text made only of short or common words still gets blanks
        val candidates = wordIndexes.filter { isImportantWord(tokens[it].text) }.ifEmpty { wordIndexes }
        val share = if (manyBlanks) MANY_BLANKS_SHARE else FEW_BLANKS_SHARE
        val minimum = if (manyBlanks) MANY_BLANKS_MINIMUM else FEW_BLANKS_MINIMUM
        val count = (candidates.size * share).roundToInt().coerceAtLeast(minimum).coerceAtMost(candidates.size)
        val hidden = candidates.shuffled(random).take(count).toSet()

        var blankIndex = 0
        return tokens.mapIndexed { index, token ->
            if (index in
                hidden
            ) {
                ExercisePart.Blank(index = blankIndex++, answer = token.text)
            } else {
                ExercisePart.Text(token.text)
            }
        }
    }

    private fun exerciseKind(target: LearningLevel): ExerciseKind = when (target) {
        LearningLevel.NOT_STARTED,
        LearningLevel.LEVEL_1_FEW_BLANKS,
        LearningLevel.LEVEL_1_MANY_BLANKS -> ExerciseKind.PLACE_WORDS

        LearningLevel.LEVEL_2_FEW_BLANKS,
        LearningLevel.LEVEL_2_MANY_BLANKS -> ExerciseKind.FIRST_LETTER

        LearningLevel.LEVEL_3_FEW_BLANKS,
        LearningLevel.LEVEL_3_MANY_BLANKS -> ExerciseKind.EMPTY_BLANKS

        LearningLevel.LEVEL_4 -> ExerciseKind.BLANK_PAGE
    }

    private companion object {
        const val FEW_BLANKS_SHARE = 0.25f
        const val MANY_BLANKS_SHARE = 0.5f
        const val FEW_BLANKS_MINIMUM = 1
        const val MANY_BLANKS_MINIMUM = 2
    }
}
