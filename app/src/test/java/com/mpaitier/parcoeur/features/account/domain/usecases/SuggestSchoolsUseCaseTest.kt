package com.mpaitier.parcoeur.features.account.domain.usecases

import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestSchoolsUseCaseTest {
    private val suggest = SuggestSchoolsUseCase()
    private val schools = listOf("Université de Nantes", "ISEN Nantes", "ISEN Toulon", "École Centrale de Nantes")

    @Test
    fun `schools starting with the text come first, accents and case ignored`() {
        assertEquals(
            listOf("ISEN Nantes", "ISEN Toulon"),
            suggest(schools, "isen")
        )
        assertEquals(
            listOf("Université de Nantes"),
            suggest(schools, "UNIVERSITE")
        )
    }

    @Test
    fun `a school containing the text is suggested too`() {
        assertEquals(
            listOf("École Centrale de Nantes", "ISEN Nantes", "Université de Nantes"),
            suggest(schools, "nantes")
        )
    }

    @Test
    fun `nothing before two letters, nor once the name is complete`() {
        assertEquals(emptyList<String>(), suggest(schools, "i"))
        assertEquals(emptyList<String>(), suggest(schools, "isen toulon"))
    }
}
