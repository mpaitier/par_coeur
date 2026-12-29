package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.shared.components.IconLine

// Learned definitions and flashcards of a course or a chapter, each with its
// icon, then the bar of how well they are known. A line is left out when there is
// nothing of its kind. A course also counts its chapters fully learned.
@Composable
fun LearnedLines(progress: LearningProgress, stats: ReviewStats) {
    if (progress.total > 0) {
        IconLine(
            iconRes = R.drawable.ic_description,
            text = stringResource(R.string.definitions_learned, progress.learned, progress.total)
        )
    }
    if (stats.flashcards.total > 0) {
        IconLine(
            iconRes = R.drawable.ic_flip,
            text = stringResource(R.string.flashcards_learned, stats.flashcards.learned, stats.flashcards.total)
        )
    }
    MasteryBar(mastery = stats.mastery)
    val chapters = stats.learnedChapters
    if (chapters.total > 0) {
        IconLine(
            iconRes = R.drawable.ic_menu_book,
            text = pluralStringResource(R.plurals.chapters_learned, chapters.total, chapters.learned, chapters.total)
        )
    }
}
