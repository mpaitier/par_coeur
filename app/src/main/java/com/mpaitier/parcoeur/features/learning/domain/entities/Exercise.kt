package com.mpaitier.parcoeur.features.learning.domain.entities

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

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
// images are those of the definition, shown as a hint.
data class Exercise(
    val definitionId: String,
    val term: String,
    val content: String,
    val targetLevel: LearningLevel,
    val kind: ExerciseKind,
    val parts: List<ExercisePart>,
    val choices: List<String>,
    val images: List<ElementImage> = emptyList()
) {
    val blanks: List<ExercisePart.Blank> get() = parts.filterIsInstance<ExercisePart.Blank>()
}

// SAME: written as expected, MISSING: forgotten, EXTRA: written but not expected
enum class DiffKind {
    SAME,
    MISSING,
    EXTRA
}

data class DiffSegment(val text: String, val kind: DiffKind)

// Result of a blank page: the differences with the definition, character by character.
// An exact copy passes at once; otherwise the user judges the errors.
data class BlankPageResult(val segments: List<DiffSegment>) {
    val isExact: Boolean get() = segments.all { it.kind == DiffKind.SAME }

    val errorCount: Int get() = segments.count { it.kind != DiffKind.SAME }
}
