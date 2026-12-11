package com.mpaitier.parcoeur.features.definition.presentation.components

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

// The definition is blurred so the user can try to remember it first; a tap
// shows it, another tap hides it again. Blur needs Android 12: before that,
// the text is simply hidden behind the hint.
@Composable
fun HiddenDefinition(content: String, revealed: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val hint = stringResource(if (revealed) R.string.definition_hide else R.string.definition_reveal)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = hint, onClick = onToggle),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                MarkdownText(
                    markdown = content,
                    modifier = if (revealed) {
                        Modifier.fillMaxWidth()
                    } else {
                        // A screen reader must not read the hidden text either
                        Modifier
                            .fillMaxWidth()
                            .blur(BLUR_RADIUS, BlurredEdgeTreatment.Unbounded)
                            .alpha(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 1f else 0f)
                            .clearAndSetSemantics { contentDescription = hint }
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    linksEnabled = revealed
                )
            }
        }
        Text(
            text = hint,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private val BLUR_RADIUS = 10.dp
