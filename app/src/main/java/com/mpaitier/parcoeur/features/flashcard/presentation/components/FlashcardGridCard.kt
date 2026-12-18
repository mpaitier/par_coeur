package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.shared.components.VisibilityLabel
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

private val CARD_HEIGHT = 200.dp

// A flashcard in the grid of its chapter: always the same size, a long text is
// cut. The flip button turns it, the answer stays blurred; a tap anywhere else
// opens the flashcard in full screen.
@Composable
fun FlashcardGridCard(flashcard: Flashcard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var flipped by rememberSaveable(flashcard.id) { mutableStateOf(false) }
    FlipCard(
        flipped = flipped,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(CARD_HEIGHT),
        front = {
            GridFace(flashcard = flashcard, showAnswer = false, onFlip = { flipped = true })
        },
        back = {
            GridFace(flashcard = flashcard, showAnswer = true, onFlip = { flipped = false })
        }
    )
}

@Composable
private fun GridFace(flashcard: Flashcard, showAnswer: Boolean, onFlip: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 12.dp, top = 4.dp, end = 4.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.weight(1f)) {
            val textModifier = Modifier
                .weight(1f)
                .padding(top = 10.dp)
            if (showAnswer) {
                HiddenText(
                    text = flashcard.answer,
                    hidden = true,
                    hint = stringResource(R.string.flashcard_answer_hidden),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = textModifier
                )
            } else {
                MarkdownText(
                    markdown = flashcard.question,
                    modifier = textModifier.clipToBounds(),
                    style = MaterialTheme.typography.titleSmall,
                    linksEnabled = false
                )
            }
            FlipButton(onClick = onFlip)
        }
        Column(
            modifier = Modifier.padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FlashcardHistory(results = flashcard.recentResults)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = shortReviewLabel(flashcard.lastReviewedAt),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VisibilityLabel(isShared = flashcard.isShared, isPublic = flashcard.isPublic, iconOnly = true)
            }
        }
    }
}
