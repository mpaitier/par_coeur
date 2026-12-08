package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R

private const val PULSE_DURATION_MS = 500
private const val PULSE_SCALE = 1.2f

// Turns a flashcard over. highlighted fills the button and makes it beat, to
// show that the answer is waiting on the other side.
@Composable
fun FlipButton(onClick: () -> Unit, modifier: Modifier = Modifier, highlighted: Boolean = false) {
    val description = stringResource(R.string.flashcard_flip)
    if (highlighted) {
        val transition = rememberInfiniteTransition(label = "flip button")
        val scale by transition.animateFloat(
            initialValue = 1f,
            targetValue = PULSE_SCALE,
            animationSpec = infiniteRepeatable(tween(PULSE_DURATION_MS), RepeatMode.Reverse),
            label = "flip button scale"
        )
        FilledIconButton(
            onClick = onClick,
            modifier = modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        ) {
            Icon(painter = painterResource(R.drawable.ic_flip), contentDescription = description)
        }
    } else {
        IconButton(onClick = onClick, modifier = modifier) {
            Icon(painter = painterResource(R.drawable.ic_flip), contentDescription = description)
        }
    }
}
