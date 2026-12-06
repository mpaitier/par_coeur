package com.mpaitier.parcoeur.features.learning.domain.entities

// Last step passed for a definition. Every exercise is a fill-in-the-blanks text:
// level 1 = place the given words, level 2 = first letter given, level 3 = empty blanks,
// level 4 = blank page. Levels 1 to 3 are passed with few blanks, then with many blanks.
//
// completedLevels is the number of fully passed levels (0 to 4), isHalfway is true when
// the next level has been passed with few blanks only.
enum class LearningLevel(val completedLevels: Int, val isHalfway: Boolean) {
    NOT_STARTED(completedLevels = 0, isHalfway = false),
    LEVEL_1_FEW_BLANKS(completedLevels = 0, isHalfway = true),
    LEVEL_1_MANY_BLANKS(completedLevels = 1, isHalfway = false),
    LEVEL_2_FEW_BLANKS(completedLevels = 1, isHalfway = true),
    LEVEL_2_MANY_BLANKS(completedLevels = 2, isHalfway = false),
    LEVEL_3_FEW_BLANKS(completedLevels = 2, isHalfway = true),
    LEVEL_3_MANY_BLANKS(completedLevels = 3, isHalfway = false),
    LEVEL_4(completedLevels = 4, isHalfway = false);

    val isLearned: Boolean get() = this == LEVEL_4

    // Next step to pass, null once the definition is learned
    fun next(): LearningLevel? = entries.getOrNull(ordinal + 1)

    // A passed exercise moves to the next step, a failed one keeps the current step
    fun afterExercise(passed: Boolean): LearningLevel = if (passed) next() ?: this else this

    companion object {
        const val LEVEL_COUNT = 4
    }
}
