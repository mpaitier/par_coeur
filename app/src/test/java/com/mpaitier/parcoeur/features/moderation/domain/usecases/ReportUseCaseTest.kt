package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.moderation.data.repositories.ReportRepositoryImpl
import com.mpaitier.parcoeur.features.moderation.domain.entities.MAX_REPORT_COMMENT_LENGTH
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportUseCaseTest {
    private val repository = ReportRepositoryImpl(InMemoryListStore())
    private val report = ReportLibraryEntryUseCase(repository, clock = { 42L })

    private val entry = LibraryEntry(
        id = "DEFINITION-mitose",
        type = LibraryItemType.DEFINITION,
        itemId = "mitose",
        title = "Mitose",
        author = "Frakas",
        ownerId = "user-frakas"
    )

    @Test
    fun `a report keeps what the user saw and the author of the item`() = runTest {
        assertTrue(report(entry, ReportTarget.CONTENT, ReportReason.SPAM, "  pub pour un site  "))

        val saved = repository.getReports().first().single()
        assertEquals(ReportTarget.CONTENT, saved.target)
        assertEquals(ReportReason.SPAM, saved.reason)
        assertEquals("pub pour un site", saved.comment)
        assertEquals("user-frakas", saved.reportedUserId)
        assertEquals("Frakas", saved.reportedUsername)
        assertEquals(LibraryItemType.DEFINITION, saved.itemType)
        assertEquals("mitose", saved.itemId)
        assertEquals("Mitose", saved.title)
        assertEquals(42L, saved.createdAt)
    }

    @Test
    fun `the reason other needs a comment`() = runTest {
        assertFalse(report(entry, ReportTarget.CONTENT, ReportReason.OTHER, "   "))
        assertTrue(repository.getReports().first().isEmpty())

        assertTrue(report(entry, ReportTarget.CONTENT, ReportReason.OTHER, "Recopié d'un manuel"))
        assertEquals(1, repository.getReports().first().size)
    }

    @Test
    fun `an author can only be reported when their id is known`() = runTest {
        assertFalse(report(entry.copy(ownerId = ""), ReportTarget.AUTHOR, ReportReason.HARASSMENT, ""))
        assertTrue(report(entry, ReportTarget.AUTHOR, ReportReason.HARASSMENT, ""))
    }

    @Test
    fun `a long comment is cut`() = runTest {
        report(entry, ReportTarget.CONTENT, ReportReason.SPAM, "a".repeat(MAX_REPORT_COMMENT_LENGTH + 50))

        assertEquals(MAX_REPORT_COMMENT_LENGTH, repository.getReports().first().single().comment.length)
    }
}
