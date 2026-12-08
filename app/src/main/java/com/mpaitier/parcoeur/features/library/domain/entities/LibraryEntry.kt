package com.mpaitier.parcoeur.features.library.domain.entities

// One shared course, chapter or definition, as the library shows and searches it.
// courseName and chapterTitle place the item (empty when it is the course or
// the chapter itself); detail is the start of a definition; author is the
// username of the user who shared it.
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
    // Words of all the fields above and their beginnings, for the search
    val keywords: List<String> = emptyList()
)
