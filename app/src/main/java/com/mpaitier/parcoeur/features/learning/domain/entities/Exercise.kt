package com.mpaitier.parcoeur.features.learning.domain.entities

// The four exercises, one per level. Levels 1 to 3 are fill-in-the-blanks texts.
enum class ExerciseKind {
    // Level 1: the missing words are given below the text and placed in the blanks
    PLACE_WORDS,

    // Level 2: the first letter of each missing word is given
    FIRST_LETTER,

    // Level 3: nothing is given
    EMPTY_BLANKS,

    // Level 4: the whole definition is written from memory
    BLANK_PAGE
}

// A piece of the definition text: kept as is, or hidden behind a blank to fill
sealed interface ExercisePart {
    data class Text(val text: String) : ExercisePart

    data class Blank(val index: Int, val answer: String) : ExercisePart
}

// targetLevel is the step reached if the exercise is passed.
// choices holds the words to place, shuffled, for PLACE_WORDS only.
data class Exercise(
    val definitionId: String,
    val term: String,
    val content: String,
    val targetLevel: LearningLevel,
    val kind: ExerciseKind,
    val parts: List<ExercisePart>,
    val choices: List<String>
) {
    val blanks: List<ExercisePart.Blank> get() = parts.filterIsInstance<ExercisePart.Blank>()
}

// Result of a blank page: the important words of the definition found or missing
data class BlankPageResult(val foundWords: List<String>, val missingWords: List<String>, val passed: Boolean) {
    val score: Float get() = if (foundWords.isEmpty() &&
        missingWords.isEmpty()
    ) {
        1f
    } else {
        foundWords.size.toFloat() / (foundWords.size + missingWords.size)
    }
}
