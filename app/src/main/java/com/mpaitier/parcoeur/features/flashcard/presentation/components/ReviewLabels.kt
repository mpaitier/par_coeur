package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// "08/12/2026" under a flashcard of the grid, or "Jamais révisée"
@Composable
fun shortReviewLabel(lastReviewedAt: Long?): String {
    val formatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT) }
    if (lastReviewedAt == null) return stringResource(R.string.flashcard_never_reviewed)
    return formatter.format(Instant.ofEpochMilli(lastReviewedAt).atZone(ZoneId.systemDefault()).toLocalDate())
}
