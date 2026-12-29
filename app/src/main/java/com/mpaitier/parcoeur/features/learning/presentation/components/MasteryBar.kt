package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import com.mpaitier.parcoeur.features.flashcard.presentation.components.resultColor
import com.mpaitier.parcoeur.features.learning.domain.entities.Mastery

private val BAR_HEIGHT = 6.dp
private const val MIN_SHARE = 0.015f

// How well the definitions and flashcards of a chapter or a course are known: one
// part per state, as wide as its share, in the colors of the training. Nothing is
// drawn without anything to learn.
@Composable
fun MasteryBar(mastery: Mastery, modifier: Modifier = Modifier) {
    val total = mastery.total
    if (total == 0) return
    // From the best known to what was never reviewed
    val parts = FlashcardStatus.entries.asReversed().mapNotNull { status ->
        mastery.counts[status]?.let { count -> status to count }
    }
    val description = parts.map { (status, count) -> masteryLabel(status, count) }.joinToString()
    Row(
        modifier = modifier
            .padding(end = 4.dp, top = 4.dp, bottom = 4.dp)
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .clip(RoundedCornerShape(percent = 50))
            .semantics { contentDescription = description }
    ) {
        parts.forEach { (status, count) ->
            // At least this share, to be seen even for one flashcard out of hundreds
            val share = maxOf(count.toFloat() / total, MIN_SHARE)
            Box(
                modifier = Modifier
                    .weight(share)
                    .fillMaxHeight()
                    .background(masteryColor(status))
            )
        }
    }
}

@Composable
private fun masteryColor(status: FlashcardStatus): Color = when (status) {
    FlashcardStatus.NEW -> MaterialTheme.colorScheme.outlineVariant
    FlashcardStatus.WRONG -> resultColor(FlashcardResult.WRONG)
    FlashcardStatus.ALMOST -> resultColor(FlashcardResult.ALMOST)
    FlashcardStatus.HINT -> resultColor(FlashcardResult.HINT)
    FlashcardStatus.RIGHT -> resultColor(FlashcardResult.RIGHT)
}

// Read by TalkBack in place of the colors
@Composable
private fun masteryLabel(status: FlashcardStatus, count: Int): String = stringResource(
    when (status) {
        FlashcardStatus.NEW -> R.string.mastery_new
        FlashcardStatus.WRONG -> R.string.mastery_wrong
        FlashcardStatus.ALMOST -> R.string.mastery_almost
        FlashcardStatus.HINT -> R.string.mastery_hint
        FlashcardStatus.RIGHT -> R.string.mastery_right
    },
    count
)

@Preview(showBackground = true)
@Composable
private fun MasteryBarPreview() {
    ParCoeurTheme {
        MasteryBar(
            mastery = Mastery(
                mapOf(
                    FlashcardStatus.RIGHT to 20,
                    FlashcardStatus.HINT to 4,
                    FlashcardStatus.ALMOST to 5,
                    FlashcardStatus.WRONG to 6,
                    FlashcardStatus.NEW to 7
                )
            )
        )
    }
}
