package com.mpaitier.parcoeur.features.moderation.data.mappers

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.moderation.data.models.ReportModel
import com.mpaitier.parcoeur.features.moderation.domain.entities.Report
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget

fun Report.toModel(): ReportModel = ReportModel(
    id = id,
    target = target.name,
    reason = reason.name,
    comment = comment,
    reportedUserId = reportedUserId,
    reportedUsername = reportedUsername,
    itemType = itemType.name,
    itemId = itemId,
    title = title,
    createdAt = createdAt
)

// null for a value this version does not know
fun ReportModel.toEntity(): Report? {
    val reportTarget = ReportTarget.entries.firstOrNull { it.name == target } ?: return null
    val reportReason = ReportReason.entries.firstOrNull { it.name == reason } ?: return null
    val type = LibraryItemType.entries.firstOrNull { it.name == itemType } ?: return null
    return Report(
        id = id,
        target = reportTarget,
        reason = reportReason,
        comment = comment,
        reportedUserId = reportedUserId,
        reportedUsername = reportedUsername,
        itemType = type,
        itemId = itemId,
        title = title,
        createdAt = createdAt
    )
}
