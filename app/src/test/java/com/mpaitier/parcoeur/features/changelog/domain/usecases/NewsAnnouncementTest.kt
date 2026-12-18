package com.mpaitier.parcoeur.features.changelog.domain.usecases

import com.mpaitier.parcoeur.features.changelog.domain.repositories.NewsAnnouncementRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsAnnouncementTest {
    private class InMemoryNewsAnnouncementRepository : NewsAnnouncementRepository {
        private var version: String? = null

        override fun lastAnnouncedVersion(): String? = version

        override fun setLastAnnouncedVersion(version: String) {
            this.version = version
        }
    }

    private val repository = InMemoryNewsAnnouncementRepository()

    @Test
    fun `an announced version shows the window once`() {
        val shouldAnnounce = ShouldAnnounceNewsUseCase(repository, "0.5.0-beta.2")

        assertTrue(shouldAnnounce())
        MarkNewsAnnouncedUseCase(repository, "0.5.0-beta.2")()
        assertFalse(shouldAnnounce())
    }

    @Test
    fun `the other versions never show it`() {
        assertFalse(ShouldAnnounceNewsUseCase(repository, "0.5.0-beta.1")())
        assertFalse(ShouldAnnounceNewsUseCase(repository, "0.5.0-beta.3")())
    }

    @Test
    fun `0_5_0-beta_2 is the version announced`() {
        assertTrue("0.5.0-beta.2" in ANNOUNCED_VERSIONS)
    }
}
