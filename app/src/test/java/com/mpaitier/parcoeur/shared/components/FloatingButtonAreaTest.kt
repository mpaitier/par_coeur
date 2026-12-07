package com.mpaitier.parcoeur.shared.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingButtonAreaTest {
    // 400 x 800 screen, 16 margin, 56 buttons, 12 gap: tops go from 16 to 728
    private val area = FloatingButtonArea(width = 400f, height = 800f, margin = 16f, buttonSize = 56f, gap = 12f)

    @Test
    fun `a dropped button sticks to the closest side inside the screen`() {
        val left = area.drop(x = 120f, y = -50f, other = null)
        assertEquals(ButtonSide.START, left.side)
        assertEquals(1f, left.height)

        val right = area.drop(x = 250f, y = 2000f, other = null)
        assertEquals(ButtonSide.END, right.side)
        assertEquals(0f, right.height)
        assertEquals(328f, area.x(right.side))
    }

    @Test
    fun `a dropped button moves away from the other one`() {
        val menu = FloatingButtonPosition(ButtonSide.END, 0f)
        val add = area.drop(x = 300f, y = 700f, other = menu)
        assertEquals(ButtonSide.END, add.side)
        assertTrue(area.y(menu) - area.y(add) >= 56f + 12f)
    }

    @Test
    fun `without room on its side the button goes to the other side`() {
        val tiny = FloatingButtonArea(width = 400f, height = 100f, margin = 16f, buttonSize = 56f, gap = 12f)
        val menu = FloatingButtonPosition(ButtonSide.END, 0f)
        assertEquals(ButtonSide.START, tiny.drop(x = 300f, y = 20f, other = menu).side)
    }

    @Test
    fun `a dropped button finds a place between several other buttons`() {
        val bottom = FloatingButtonPosition(ButtonSide.END, 0f)
        val above = area.drop(x = 300f, y = 728f, other = bottom)
        val third = area.drop(x = 300f, y = 700f, others = listOf(bottom, above))

        assertEquals(ButtonSide.END, third.side)
        listOf(bottom, above).forEach { assertTrue(kotlin.math.abs(area.y(it) - area.y(third)) >= 56f + 12f - 0.5f) }
    }

    @Test
    fun `the open menu pushes the button under its entries above them`() {
        val menu = FloatingButtonPosition(ButtonSide.END, 0f)
        val add = area.drop(x = 300f, y = 700f, other = menu)
        // Entries from 728 - 12 - 228 = 488 up to 716
        val moved = area.clearMenu(menu, menuLength = 228f, upwards = true, buttons = mapOf("add" to add))

        val pushed = moved.getValue("add")
        assertEquals(ButtonSide.END, pushed.side)
        assertEquals(488f - 12f - 56f, area.y(pushed), 0.5f)
    }

    @Test
    fun `buttons away from the menu entries do not move`() {
        val menu = FloatingButtonPosition(ButtonSide.END, 0f)
        val add = FloatingButtonPosition(ButtonSide.START, 0f)
        val high = FloatingButtonPosition(ButtonSide.END, 1f)
        val buttons = mapOf("add" to add, "high" to high)

        assertEquals(buttons, area.clearMenu(menu, menuLength = 228f, upwards = true, buttons = buttons))
    }

    @Test
    fun `without room past the entries the button goes to the other side`() {
        val menu = FloatingButtonPosition(ButtonSide.END, 0f)
        val add = area.drop(x = 300f, y = 600f, other = menu)
        val moved = area.clearMenu(menu, menuLength = 700f, upwards = true, buttons = mapOf("add" to add))

        assertEquals(ButtonSide.START, moved.getValue("add").side)
    }
}
