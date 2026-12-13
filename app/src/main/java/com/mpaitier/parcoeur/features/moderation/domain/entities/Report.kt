package com.mpaitier.parcoeur.features.moderation.domain.entities

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType

// Longest comment kept with a report
const val MAX_REPORT_COMMENT_LENGTH = 500

enum class ReportReason {
    INAPPROPRIATE,
    HARASSMENT,
    PERSONAL_DATA,
    COPYRIGHT,
    SPAM,
    OTHER
}

// What is reported: the shared item itself, or the user who shared it
enum class ReportTarget {
    CONTENT,
    AUTHOR
}

// A report sent from the library. It keeps what the user saw (title, username),
// so it can still be understood if the item is changed or deleted afterwards.
data class Report(
    val id: String,
    val target: ReportTarget,
    val reason: ReportReason,
    val comment: String,
    val reportedUserId: String,
    val reportedUsername: String,
    val itemType: LibraryItemType,
    val itemId: String,
    val title: String,
    val createdAt: Long
)
