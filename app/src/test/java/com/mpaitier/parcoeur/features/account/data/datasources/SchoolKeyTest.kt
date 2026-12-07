package com.mpaitier.parcoeur.features.account.data.datasources

import org.junit.Assert.assertEquals
import org.junit.Test

class SchoolKeyTest {
    @Test
    fun `the same school typed differently has the same key`() {
        assertEquals("ecole-centrale-de-nantes", schoolKey(" École Centrale de Nantes "))
        assertEquals(schoolKey("ISEN Nantes"), schoolKey("isen-nantes"))
    }

    @Test
    fun `a name without letters nor digits has no key`() {
        assertEquals("", schoolKey(" - "))
    }
}
