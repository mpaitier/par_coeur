package com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels

import org.junit.Assert.assertEquals
import org.junit.Test

class AnswerTemplateTest {
    private val template = "- Origine :\n- Trajet :"

    @Test
    fun `an empty answer becomes the template`() {
        assertEquals(template, withTemplate("  \n", template))
    }

    @Test
    fun `the template goes after what is written, on its own line`() {
        assertEquals("Muscle du cou\n$template", withTemplate("Muscle du cou\n\n", template))
    }
}
