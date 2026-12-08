package com.mpaitier.parcoeur.features.flashcard.presentation.components

import android.os.Build
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val BLUR_RADIUS = 10.dp

// The answer of a flashcard, blurred until the user chooses to see it. Blur
// needs Android 12: before that, the text is simply hidden. hint is what a
// screen reader says instead of the hidden text.
@Composable
fun HiddenText(
    text: String,
    hidden: Boolean,
    hint: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(
        text = text,
        modifier = if (hidden) {
            modifier
                .blur(BLUR_RADIUS, BlurredEdgeTreatment.Unbounded)
                .alpha(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 1f else 0f)
                .clearAndSetSemantics { contentDescription = hint }
        } else {
            modifier
        },
        style = style,
        overflow = overflow
    )
}
