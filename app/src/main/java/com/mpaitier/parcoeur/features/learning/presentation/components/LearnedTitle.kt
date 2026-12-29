package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme

// Fixed colors, like the results: the green means learned in every course
private val BADGE_COLOR = Color(0xFF2E7D32)
private val BADGE_CONTENT_COLOR = Color.White

// Title of a chapter or course card, with a green badge once everything in it is
// learned. A long title wraps, the badge keeps its size.
@Composable
fun LearnedTitle(title: String, isLearned: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.titleMedium
        )
        if (isLearned) LearnedBadge()
    }
}

@Composable
private fun LearnedBadge() {
    Row(
        modifier = Modifier
            .background(color = BADGE_COLOR, shape = CircleShape)
            .padding(start = 6.dp, top = 2.dp, end = 10.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = BADGE_CONTENT_COLOR
        )
        Text(
            text = stringResource(R.string.learned_badge),
            style = MaterialTheme.typography.labelMedium,
            color = BADGE_CONTENT_COLOR,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LearnedTitlePreview() {
    ParCoeurTheme {
        LearnedTitle(title = "La cellule", isLearned = true)
    }
}
