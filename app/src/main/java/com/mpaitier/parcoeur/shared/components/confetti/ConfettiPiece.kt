package com.mpaitier.parcoeur.shared.components.confetti

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

// How fast the air slows a piece down, per second
private const val DRAG = 2.5f

// Speeds in dp per second: thrown by the explosion, then falling
private const val MIN_THROW = 250f
private const val MAX_THROW = 1_500f
private const val MIN_FALL = 220f
private const val MAX_FALL = 380f

// Part of the throw that sends every piece upwards, to open like a fountain
private const val LIFT = 350f

private const val MIN_SIZE = 6f
private const val MAX_SIZE = 11f
private const val MAX_TURNS_PER_SECOND = 1.5f
private const val DEGREES_PER_TURN = 360f

// One piece of paper. Its place is computed from the time since the explosion, so
// nothing has to be remembered from one frame to the next. Distances are in dp
// from the center of the explosion, y going down.
data class ConfettiPiece(
    val throwX: Float,
    val throwY: Float,
    val fallSpeed: Float,
    val size: Float,
    val turnsPerSecond: Float,
    val startAngle: Float,
    val colorIndex: Int
) {
    // The throw fades with the drag, until only the fall is left
    fun x(seconds: Float): Float = throwX * travel(seconds)

    fun y(seconds: Float): Float = throwY * travel(seconds) + fallSpeed * (seconds - travel(seconds))

    fun angle(seconds: Float): Float = startAngle + turnsPerSecond * seconds * DEGREES_PER_TURN

    // Visible share of the width, from 0 (seen from the side) to 1: the paper flips as it falls
    fun widthShare(seconds: Float): Float =
        abs(cos(startAngle + 2f * PI.toFloat() * turnsPerSecond * seconds * FLIPS_PER_TURN))

    // Seconds covered at full speed that go as far as the slowed throw
    private fun travel(seconds: Float): Float = (1f - exp(-DRAG * seconds)) / DRAG

    companion object {
        private const val FLIPS_PER_TURN = 1.3f
    }
}

// Pieces thrown in every direction, with colors taken among colorCount
fun confettiPieces(count: Int, colorCount: Int, random: Random = Random.Default): List<ConfettiPiece> = List(count) {
    val direction = random.between(0f, 2f * PI.toFloat())
    val speed = random.between(MIN_THROW, MAX_THROW)
    ConfettiPiece(
        throwX = cos(direction) * speed,
        throwY = sin(direction) * speed - LIFT,
        fallSpeed = random.between(MIN_FALL, MAX_FALL),
        size = random.between(MIN_SIZE, MAX_SIZE),
        turnsPerSecond = random.between(-MAX_TURNS_PER_SECOND, MAX_TURNS_PER_SECOND),
        startAngle = random.between(0f, DEGREES_PER_TURN),
        colorIndex = random.nextInt(colorCount)
    )
}

private fun Random.between(min: Float, max: Float): Float = min + nextFloat() * (max - min)
