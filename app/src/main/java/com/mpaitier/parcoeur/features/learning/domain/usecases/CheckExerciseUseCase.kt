package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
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

    // A blank page must match the definition character by character. Only the spaces
    // at both ends, the kind of line breaks and the Markdown are ignored: on both sides,
    // the formatting is removed before comparing.
    fun checkBlankPage(content: String, written: String): BlankPageResult =
        BlankPageResult(segments = diffCharacters(cleanText(content), cleanText(written)))

    private fun cleanText(text: String): String = markdownToPlainText(text.replace("\r\n", "\n")).trim()
}
