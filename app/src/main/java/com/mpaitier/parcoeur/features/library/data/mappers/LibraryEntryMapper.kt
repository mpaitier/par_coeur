package com.mpaitier.parcoeur.features.library.data.mappers

import com.mpaitier.parcoeur.features.library.data.models.LibraryEntryModel
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType

fun LibraryEntry.toModel(): LibraryEntryModel = LibraryEntryModel(
    id = id,
    type = type.name,
    itemId = itemId,
    title = title,
    courseName = courseName,
    chapterTitle = chapterTitle,
    detail = detail,
    teachers = teachers,
    school = school,
    promo = promo,
    author = author,
    keywords = keywords
)

// null for a type this version does not know
fun LibraryEntryModel.toEntity(): LibraryEntry? {
    val itemType = LibraryItemType.entries.firstOrNull { it.name == type } ?: return null
    return LibraryEntry(
        id = id,
        type = itemType,
        itemId = itemId,
        title = title,
        courseName = courseName,
        chapterTitle = chapterTitle,
        detail = detail,
        teachers = teachers,
        school = school,
        promo = promo,
        author = author,
        keywords = keywords
    )
}
