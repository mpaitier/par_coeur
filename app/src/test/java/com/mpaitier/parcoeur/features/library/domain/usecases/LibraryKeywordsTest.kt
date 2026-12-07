package com.mpaitier.parcoeur.features.library.domain.usecases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryKeywordsTest {
    @Test
    fun `search words are lower case, without accents or punctuation`() {
        assertEquals(listOf("ecologie", "generale", "m2"), searchTokens("  Écologie générale, M2 !"))
    }

    @Test
    fun `one letter words are ignored`() {
        // "à" and the "l" of "l’ADN" are dropped, "la" (two letters) is kept
        assertEquals(listOf("la", "cellule", "adn"), searchTokens("La cellule à l’ADN"))
    }

    @Test
    fun `keywords hold the beginnings of every word`() {
        val keywords = libraryKeywords(listOf("Mitose", "Mme Martin"))

        assertTrue(keywords.containsAll(listOf("mi", "mit", "mito", "mitos", "mitose", "mm", "mme", "ma", "martin")))
        assertFalse("m" in keywords)
    }

    @Test
    fun `a search word matches the keywords of the same text`() {
        val keywords = libraryKeywords(listOf("Biologie cellulaire", "ISEN Nantes"))

        searchTokens("bio CELL isen").forEach { assertTrue(it, it in keywords) }
    }
}
