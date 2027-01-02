package com.mpaitier.parcoeur.shared.components.confetti

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfettiPieceTest {
    private val pieces = confettiPieces(count = 200, colorCount = 7, random = Random(1))

    @Test
    fun `every piece starts from the center of the explosion`() {
        pieces.forEach {
            assertEquals(0f, it.x(0f), 0.001f)
            assertEquals(0f, it.y(0f), 0.001f)
        }
    }

    @Test
    fun `the explosion goes both ways and up, then everything falls`() {
        assertTrue(pieces.any { it.x(0.3f) < -50f } && pieces.any { it.x(0.3f) > 50f })
        assertTrue(pieces.any { it.y(0.3f) < -50f })
        assertTrue(pieces.all { it.y(4f) > it.y(3f) })
    }

    @Test
    fun `the colors and the widths stay in their range`() {
        assertTrue(pieces.all { it.colorIndex in 0..6 })
        assertTrue(pieces.all { it.widthShare(1.7f) in 0f..1f })
    }
}
