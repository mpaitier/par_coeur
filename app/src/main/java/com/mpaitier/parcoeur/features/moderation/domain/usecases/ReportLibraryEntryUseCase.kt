package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.moderation.domain.entities.MAX_REPORT_COMMENT_LENGTH
import com.mpaitier.parcoeur.features.moderation.domain.entities.Report
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.moderation.domain.repositories.ReportRepository
import java.util.UUID

// Reports a library result or its author. The comment is optional, except for
// the reason OTHER where it is the only explanation. false when the report is
// refused (OTHER without a comment, author unknown).
class ReportLibraryEntryUseCase(
    private val repository: ReportRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(
        entry: LibraryEntry,
        target: ReportTarget,
        reason: ReportReason,
        comment: String
    ): Boolean {
        val trimmed = comment.trim().take(MAX_REPORT_COMMENT_LENGTH)
        if (reason == ReportReason.OTHER && trimmed.isEmpty()) return false
        if (target == ReportTarget.AUTHOR && entry.ownerId.isBlank()) return false
        repository.addReport(
            Report(
                id = UUID.randomUUID().toString(),
                target = target,
                reason = reason,
                comment = trimmed,
                reportedUserId = entry.ownerId,
                reportedUsername = entry.author,
                itemType = entry.type,
                itemId = entry.itemId,
                title = entry.title,
                createdAt = clock()
            )
        )
        return true
    }
}
