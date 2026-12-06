package com.mpaitier.parcoeur.features.chapter.domain.entities

// position gives the chapter number when the course numbers its chapters, starting at 1.
// createdAt is the creation time in epoch milliseconds, used to sort by creation.
data class Chapter(val id: String, val courseId: String, val title: String, val position: Int, val createdAt: Long = 0L)
