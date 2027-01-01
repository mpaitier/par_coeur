package com.mpaitier.parcoeur.shared.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val HOLD_MS = 2_000
private const val EMPTY_MS = 200

// Button of a destructive action, which only runs once the finger has stayed
// on it for two seconds. It fills up meanwhile, and empties if released early.
@Composable
fun HoldButton(text: String, onHeld: () -> Unit, modifier: Modifier = Modifier) {
    val currentOnHeld by rememberUpdatedState(onHeld)
    var isPressed by remember { mutableStateOf(false) }
    // Timed apart from the animation, which ends at once on a phone with the animations turned off
    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(HOLD_MS.toLong())
            currentOnHeld()
        }
    }
    val fill = animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) HOLD_MS else EMPTY_MS, easing = LinearEasing),
        label = "hold"
    )
    val fillColor = MaterialTheme.colorScheme.errorContainer

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .drawBehind { drawRect(color = fillColor, size = size.copy(width = size.width * fill.value)) }
            .border(width = 1.dp, color = MaterialTheme.colorScheme.error, shape = CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            isPressed = false
                        }
                    }
                )
            }
            // A screen reader activates it without holding: its double tap is already deliberate
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick {
                    currentOnHeld()
                    true
                }
            }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
    }
}
