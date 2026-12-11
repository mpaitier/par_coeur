package com.mpaitier.parcoeur.features.flashcard.presentation.components

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

private val BLUR_RADIUS = 10.dp

// The answer of a flashcard, written in Markdown, blurred until the user chooses
// to see it. Blur needs Android 12: before that, the text is simply hidden. hint
// is what a screen reader says instead of the hidden text. A text too long for
// its place is cut, and its links only open once it shows.
@Composable
fun HiddenText(text: String, hidden: Boolean, hint: String, style: TextStyle, modifier: Modifier = Modifier) {
    MarkdownText(
        markdown = text,
        modifier = if (hidden) {
            modifier
                .clipToBounds()
                .blur(BLUR_RADIUS, BlurredEdgeTreatment.Unbounded)
                .alpha(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 1f else 0f)
                .clearAndSetSemantics { contentDescription = hint }
        } else {
            modifier.clipToBounds()
        },
        style = style,
        linksEnabled = !hidden
    )
}
