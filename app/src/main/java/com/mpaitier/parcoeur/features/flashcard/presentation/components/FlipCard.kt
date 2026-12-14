package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout

private const val FLIP_DURATION_MS = 400
private const val HALF_TURN = 180f
private const val QUARTER_TURN = 90f

// Keeps the turn from looking stretched on large cards
private const val CAMERA_DISTANCE = 16f

// A card with two faces that turns over. The back face shows once the card
// has turned past its edge. The card needs a bounded size: each face fills it.
// With fitContent, the card instead takes the height of its taller face, so it
// keeps the same size while it turns; it still needs a bounded maximum height.
// axisAngle tilts the axis of the turn (0 = vertical axis, in degrees) and
// direction (1 or -1) chooses the side it starts from. With a tilted axis the
// card also spins a little, so it always lands straight.
@Composable
fun FlipCard(
    flipped: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.cardColors(),
    axisAngle: Float = 0f,
    direction: Float = 1f,
    fitContent: Boolean = false,
    front: @Composable BoxScope.() -> Unit,
    back: @Composable BoxScope.() -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) HALF_TURN else 0f,
        animationSpec = tween(FLIP_DURATION_MS),
        label = "flip"
    )
    Card(
        modifier = modifier
            // Tilt the axis, turn around it, then spin back: a turn of a
            // half circle ends exactly like a turn around the vertical axis
            .graphicsLayer { rotationZ = axisAngle * (1f - 2f * rotation / HALF_TURN) }
            .graphicsLayer {
                rotationY = rotation * direction
                cameraDistance = CAMERA_DISTANCE * density
            }
            .graphicsLayer { rotationZ = -axisAngle }
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        colors = colors
    ) {
        val showFront = rotation <= QUARTER_TURN
        if (fitContent) {
            FacesOfTallerHeight(showFront = showFront, front = front, back = back)
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                if (showFront) {
                    front()
                } else {
                    BackFace(modifier = Modifier.fillMaxSize(), content = back)
                }
            }
        }
    }
}

// Turned back, so its text does not read mirrored
@Composable
private fun BackFace(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier = modifier.graphicsLayer { rotationY = HALF_TURN }, content = content)
}

// Measures both faces and takes the larger size, but only places the visible
// one: the hidden face is neither drawn nor touchable
@Composable
private fun FacesOfTallerHeight(
    showFront: Boolean,
    front: @Composable BoxScope.() -> Unit,
    back: @Composable BoxScope.() -> Unit
) {
    Layout(
        contents = listOf<@Composable () -> Unit>({ Box(content = front) }, { BackFace(content = back) })
    ) { (frontMeasurables, backMeasurables), constraints ->
        val frontFace = frontMeasurables.first().measure(constraints)
        val backFace = backMeasurables.first().measure(constraints)
        layout(maxOf(frontFace.width, backFace.width), maxOf(frontFace.height, backFace.height)) {
            (if (showFront) frontFace else backFace).place(0, 0)
        }
    }
}
