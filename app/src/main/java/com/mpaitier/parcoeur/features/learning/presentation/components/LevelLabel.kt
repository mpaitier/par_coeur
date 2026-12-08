package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun levelLabel(level: LearningLevel): String = stringResource(
    when (level) {
        LearningLevel.NOT_STARTED -> R.string.level_not_started
        LearningLevel.LEVEL_1_FEW_BLANKS -> R.string.level_1_few_blanks
        LearningLevel.LEVEL_1_MANY_BLANKS -> R.string.level_1_many_blanks
        LearningLevel.LEVEL_2_FEW_BLANKS -> R.string.level_2_few_blanks
        LearningLevel.LEVEL_2_MANY_BLANKS -> R.string.level_2_many_blanks
        LearningLevel.LEVEL_3_FEW_BLANKS -> R.string.level_3_few_blanks
        LearningLevel.LEVEL_3_MANY_BLANKS -> R.string.level_3_many_blanks
        LearningLevel.LEVEL_4 -> R.string.level_4
    }
)

// "Passer au niveau suivant", or "S'entraîner" once the definition is learned
@StringRes
fun exerciseActionRes(level: LearningLevel): Int =
    if (level.isLearned) R.string.exercise_action_train else R.string.exercise_action_next_level

// "Dernière révision : 6 déc. 2026", or "Jamais révisée"
@Composable
fun lastPracticeLabel(lastPracticedAt: Long?): String {
    val formatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
    if (lastPracticedAt == null) return stringResource(R.string.definition_never_practiced)
    val date = Instant.ofEpochMilli(lastPracticedAt).atZone(ZoneId.systemDefault()).toLocalDate()
    return stringResource(R.string.definition_last_practice, formatter.format(date))
}

// Same for a chapter or a course, from its most recent review: "Dernière
// révision : 6 déc. 2026", or "Pas encore de révision"
@Composable
fun groupReviewLabel(lastReviewedAt: Long?): String =
    if (lastReviewedAt == null) stringResource(R.string.group_never_reviewed) else lastPracticeLabel(lastReviewedAt)
