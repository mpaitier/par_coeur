package com.mpaitier.parcoeur.core.markdown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarkdownEditingTest {
    @Test
    fun `bold wraps the selection and keeps it selected`() {
        val result = applyMarkdownAction(MarkdownEdit("un mot ici", 3, 6), MarkdownAction.BOLD)

        assertEquals(MarkdownEdit("un **mot** ici", 5, 8), result)
    }

    @Test
    fun `bold again removes the markers`() {
        val result = applyMarkdownAction(MarkdownEdit("un **mot** ici", 5, 8), MarkdownAction.BOLD)

        assertEquals(MarkdownEdit("un mot ici", 3, 6), result)
    }

    @Test
    fun `italic with no selection puts the cursor between the markers`() {
        val result = applyMarkdownAction(MarkdownEdit("ab", 1), MarkdownAction.ITALIC)

        assertEquals(MarkdownEdit("a__b", 2), result)
    }

    @Test
    fun `code over several lines makes a code block`() {
        val result = applyMarkdownAction(MarkdownEdit("a\nb", 0, 3), MarkdownAction.CODE)

        assertEquals(MarkdownEdit("```\na\nb\n```", 4, 7), result)
    }

    @Test
    fun `link selects the address to replace`() {
        val result = applyMarkdownAction(MarkdownEdit("voir site", 5, 9), MarkdownAction.LINK)

        assertEquals(MarkdownEdit("voir [site](url)", 12, 15), result)
    }

    @Test
    fun `link around an address puts the cursor in the text`() {
        val result = applyMarkdownAction(MarkdownEdit("https://a.fr", 0, 12), MarkdownAction.LINK)

        assertEquals(MarkdownEdit("[](https://a.fr)", 1), result)
    }

    @Test
    fun `numbered list numbers every selected line`() {
        val result = applyMarkdownAction(MarkdownEdit("a\nb\n\nc", 0, 6), MarkdownAction.NUMBERED_LIST)

        assertEquals("1. a\n2. b\n\n3. c", result.text)
    }

    @Test
    fun `a list button on a list of another kind replaces its markers`() {
        val result = applyMarkdownAction(MarkdownEdit("- a\n- b", 0, 7), MarkdownAction.TASK_LIST)

        assertEquals("- [ ] a\n- [ ] b", result.text)
    }

    @Test
    fun `bulleted list again removes the markers and keeps the cursor`() {
        val result = applyMarkdownAction(MarkdownEdit("x\n- abc", 5), MarkdownAction.BULLETED_LIST)

        assertEquals(MarkdownEdit("x\nabc", 3), result)
    }

    @Test
    fun `heading prefixes the line of the cursor`() {
        val result = applyMarkdownAction(MarkdownEdit("Titre", 2), MarkdownAction.HEADING)

        assertEquals(MarkdownEdit("### Titre", 6), result)
    }

    @Test
    fun `a line break after a list item starts the next item`() {
        val result = continueMarkdownList(MarkdownEdit("1. a", 4), MarkdownEdit("1. a\n", 5))

        assertEquals(MarkdownEdit("1. a\n2. ", 8), result)
    }

    @Test
    fun `a line break after a checked task starts an unchecked one`() {
        val result = continueMarkdownList(MarkdownEdit("  - [x] a", 9), MarkdownEdit("  - [x] a\n", 10))

        assertEquals(MarkdownEdit("  - [x] a\n  - [ ] ", 18), result)
    }

    @Test
    fun `a line break on an empty item ends the list`() {
        val result = continueMarkdownList(MarkdownEdit("- a\n- ", 6), MarkdownEdit("- a\n- \n", 7))

        assertEquals(MarkdownEdit("- a\n", 4), result)
    }

    @Test
    fun `other changes are left alone`() {
        assertNull(continueMarkdownList(MarkdownEdit("a", 1), MarkdownEdit("a\n", 2)))
        assertNull(continueMarkdownList(MarkdownEdit("- a", 3), MarkdownEdit("- ab", 4)))
    }
}
