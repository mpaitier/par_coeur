package com.mpaitier.parcoeur.shared.components

import kotlin.math.abs
import kotlin.math.max

enum class ButtonSide {
    START,
    END;

    val opposite: ButtonSide get() = if (this == START) END else START
}

// Where a floating button rests: against one side of the screen, at a height given
// as a share of the free space (0 = lowest place, 1 = highest)
data class FloatingButtonPosition(val side: ButtonSide, val height: Float)

// Free space of the floating buttons, in pixels: they keep a margin from every edge
// and a gap between each other. y is the top of a button.
class FloatingButtonArea(
    private val width: Float,
    height: Float,
    private val margin: Float,
    private val buttonSize: Float,
    private val gap: Float
) {
    private val minY = margin
    private val maxY = max(margin, height - margin - buttonSize)

    fun x(side: ButtonSide): Float = if (side == ButtonSide.START) margin else width - margin - buttonSize

    fun y(position: FloatingButtonPosition): Float = maxY - position.height * (maxY - minY)

    // A button dropped with its top left corner at (x, y) goes to the closest side,
    // stays inside the screen and moves away from the other buttons if they overlap
    fun drop(x: Float, y: Float, others: List<FloatingButtonPosition>): FloatingButtonPosition {
        val side = if (x + buttonSize / 2 < width / 2) ButtonSide.START else ButtonSide.END
        return place(side, y.coerceIn(minY, maxY), others)
    }

    fun drop(x: Float, y: Float, other: FloatingButtonPosition?): FloatingButtonPosition =
        drop(x, y, listOfNotNull(other))

    // Same rule for a button that did not move, when the screen size changes
    fun keepApart(position: FloatingButtonPosition, others: List<FloatingButtonPosition>): FloatingButtonPosition =
        place(position.side, y(position), others)

    fun keepApart(position: FloatingButtonPosition, other: FloatingButtonPosition): FloatingButtonPosition =
        keepApart(position, listOf(other))

    private fun place(side: ButtonSide, y: Float, others: List<FloatingButtonPosition>): FloatingButtonPosition {
        val distance = buttonSize + gap
        val taken = others.filter { it.side == side }.map { y(it) }
        fun fits(candidate: Float) =
            candidate in minY..maxY && taken.all { abs(candidate - it) >= distance - TOLERANCE }
        if (fits(y)) return position(side, y)
        // Just above or just below another button, the closest that fits; else the other side
        val free = taken.flatMap { listOf(it - distance, it + distance) }
            .filter { fits(it) }
            .minByOrNull { abs(it - y) }
        return if (free != null) position(side, free) else position(side.opposite, y)
    }

    private fun position(side: ButtonSide, y: Float): FloatingButtonPosition {
        val share = if (maxY == minY) 0f else ((maxY - y) / (maxY - minY)).coerceIn(0f, 1f)
        return FloatingButtonPosition(side, share)
    }
}

// Rounding margin, in pixels, when two buttons are exactly one gap apart
private const val TOLERANCE = 0.5f
