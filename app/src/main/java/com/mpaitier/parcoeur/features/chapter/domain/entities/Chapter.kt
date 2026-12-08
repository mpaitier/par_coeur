package com.mpaitier.parcoeur.features.chapter.domain.entities

// position gives the chapter number when the course numbers its chapters, starting at 1.
// createdAt is the creation time in epoch milliseconds, used to sort by creation.
// teacherIds lists the teachers of the course who teach this chapter.
// isPublic is the choice made on the chapter (public unless made private);
// isShared tells whether it is really in the library: its course is public too.
data class Chapter(
    val id: String,
    val courseId: String,
    val title: String,
    val position: Int,
    val createdAt: Long = 0L,
    val teacherIds: List<String> = emptyList(),
    val isPublic: Boolean = true,
    val isShared: Boolean = false,
    // Id of the library item it was copied from; empty when the user created it
    val sourceId: String = ""
)
