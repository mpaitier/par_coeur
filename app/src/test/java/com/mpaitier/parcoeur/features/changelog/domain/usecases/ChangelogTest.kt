package com.mpaitier.parcoeur.features.changelog.domain.usecases

import com.mpaitier.parcoeur.features.changelog.domain.repositories.ChangelogRepository
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangelogTest {
    private val parse = ParseChangelogUseCase()

    private val sample = """
        # Changelog

        Toutes les évolutions notables.

        ## [Non publié]

        ### Ajouté

        - Un onglet « Nouveautés ».

        ## [0.5.0-beta.1] - 2026-12-17

        Chapitres regroupés par prof.

        ### Ajouté

        - Les profs d'un chapitre.

        ## [0.1.0-alpha.1] - 2026-12-06

        - Première version.

        [Non publié]: https://github.com/mpaitier/par_coeur/compare/v0.5.0-beta.1...main
        [0.5.0-beta.1]: https://github.com/mpaitier/par_coeur/compare/v0.1.0-alpha.1...v0.5.0-beta.1
    """.trimIndent()

    private class FakeChangelogRepository(private val text: String?) : ChangelogRepository {
        override suspend fun read(): String? = text
    }

    @Test
    fun `versions are cut in the order of the file, with their date`() {
        val releases = parse(sample)

        assertEquals(listOf("Non publié", "0.5.0-beta.1", "0.1.0-alpha.1"), releases.map { it.version })
        assertNull(releases[0].date)
        assertTrue(releases[0].isUnreleased)
        assertEquals(LocalDate.of(2026, 12, 17), releases[1].date)
    }

    @Test
    fun `a version keeps its text but not the title, the introduction or the links`() {
        val releases = parse(sample)

        assertEquals("Chapitres regroupés par prof.\n\n### Ajouté\n\n- Les profs d'un chapitre.", releases[1].body)
        assertEquals("- Première version.", releases[2].body)
        assertFalse(releases.any { "https://" in it.body || "Toutes les évolutions" in it.body })
    }

    @Test
    fun `the next version only shows in test builds`() = runTest {
        val repository = FakeChangelogRepository(sample)

        val forUsers = GetChangelogUseCase(repository, showUnreleased = false)()
        val forTests = GetChangelogUseCase(repository, showUnreleased = true)()

        assertEquals(listOf("0.5.0-beta.1", "0.1.0-alpha.1"), forUsers?.map { it.version })
        assertEquals("Non publié", forTests?.first()?.version)
    }

    @Test
    fun `an unreadable changelog gives null`() = runTest {
        assertNull(GetChangelogUseCase(FakeChangelogRepository(null), showUnreleased = false)())
    }

    @Test
    fun `the changelog of the repository has a dated version for each title`() {
        val file = listOf(File("CHANGELOG.md"), File("../CHANGELOG.md")).first { it.exists() }
        val releases = parse(file.readText())
        val titles = file.readLines().count { it.startsWith("## [") }

        assertEquals(titles, releases.size)
        assertTrue(releases.filterNot { it.isUnreleased }.all { it.date != null && it.body.isNotBlank() })
    }
}
