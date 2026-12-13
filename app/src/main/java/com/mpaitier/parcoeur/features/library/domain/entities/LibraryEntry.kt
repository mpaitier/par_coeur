package com.mpaitier.parcoeur.features.library.domain.entities

import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel

// One shared course, chapter or definition, as the library shows and searches it.
// courseName and chapterTitle place the item (empty when it is the course or
// the chapter itself); detail is the start of a definition; author is the
// username of the user who shared it, ownerId their user id (empty for the
// entries built on this phone, it is only read back from Firestore).
data class LibraryEntry(
    val id: String,
    val type: LibraryItemType,
    val itemId: String,
    val title: String,
    val courseName: String = "",
    val chapterTitle: String = "",
    val detail: String = "",
    val teachers: List<String> = emptyList(),
    val school: String = "",
    val promo: String = "",
    val author: String = "",
    val ownerId: String = "",
    // Year of study and period of the course the item belongs to, as the author
    // placed it; level is null when the course has no year
    val level: StudyLevel? = null,
    val naming: LevelNaming = LevelNaming.DEGREE,
    val periodType: PeriodType? = null,
    val period: Int = 0,
    // Words of all the fields above and their beginnings, for the search
    val keywords: List<String> = emptyList()
)
