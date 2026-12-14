package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.transfer.domain.entities.DuplicatePolicy
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExistingTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportPlan
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermReplacement
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanTermImportUseCaseTest {
    private val plan = PlanTermImportUseCase()

    private val existing = listOf(
        ExistingTerm(id = "1", term = "Mitose", content = "ancienne"),
        ExistingTerm(id = "2", term = "Méiose", content = "même")
    )

    private val entries = listOf(
        TermEntry(" mitose ", "nouvelle"),
        TermEntry("ADN", "molécule"),
        TermEntry("adn", "acide"),
        TermEntry("Méiose", "même")
    )

    @Test
    fun `duplicates are found in the chapter and earlier in the list`() {
        assertEquals(setOf(0, 2, 3), plan.duplicates(entries, existing))
    }

    @Test
    fun `skip leaves the duplicates out`() {
        assertEquals(
            TermImportPlan(additions = listOf(TermEntry("ADN", "molécule")), replacements = emptyList(), ignored = 3),
            plan(entries, existing, DuplicatePolicy.SKIP)
        )
    }

    @Test
    fun `replace updates the chapter and keeps the last definition of the list`() {
        assertEquals(
            TermImportPlan(
                additions = listOf(TermEntry("adn", "acide")),
                replacements = listOf(TermReplacement(id = "1", term = "Mitose", content = "nouvelle")),
                ignored = 2
            ),
            plan(entries, existing, DuplicatePolicy.REPLACE)
        )
    }

    @Test
    fun `keep both adds everything`() {
        assertEquals(
            TermImportPlan(additions = entries, replacements = emptyList(), ignored = 0),
            plan(entries, existing, DuplicatePolicy.KEEP_BOTH)
        )
    }
}
