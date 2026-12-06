package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.learning.domain.entities.BlankPageResult
import com.mpaitier.parcoeur.features.learning.domain.entities.Exercise

// Correction of the exercises
class CheckExerciseUseCase {
    // Indexes of the blanks filled correctly; the exercise is passed when all are
    fun correctBlanks(exercise: Exercise, answers: Map<Int, String>): Set<Int> = exercise.blanks
        .filter { blank -> isCorrectAnswer(blank.answer, answers[blank.index].orEmpty()) }
        .map { it.index }
        .toSet()

    fun isPassed(exercise: Exercise, answers: Map<Int, String>): Boolean =
        correctBlanks(exercise, answers).size == exercise.blanks.size

    // A blank page is passed when it contains at least 80 % of the important words
    // of the definition, whatever their order
    fun checkBlankPage(content: String, written: String): BlankPageResult {
        val importantWords = tokenize(content)
            .filter { it.isWord && isImportantWord(it.text) }
            .map { it.text }
            .distinctBy { normalizeWord(it) }
        val writtenWords = tokenize(written).filter { it.isWord }.map { normalizeWord(it.text) }.toSet()
        val (found, missing) = importantWords.partition { normalizeWord(it) in writtenWords }
        val passed = if (importantWords.isEmpty()) {
            written.isNotBlank()
        } else {
            found.size >=
                importantWords.size * PASS_SHARE
        }
        return BlankPageResult(foundWords = found, missingWords = missing, passed = passed)
    }

    private companion object {
        const val PASS_SHARE = 0.8f
    }
}
