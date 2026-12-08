package com.mpaitier.parcoeur.features.library.data.mappers

import com.mpaitier.parcoeur.features.library.data.models.LibraryEntryModel
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel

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
    level = level?.name.orEmpty(),
    naming = naming.name,
    periodType = periodType?.name.orEmpty(),
    period = period,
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
        level = StudyLevel.entries.firstOrNull { it.name == level },
        naming = LevelNaming.entries.firstOrNull { it.name == naming } ?: LevelNaming.DEGREE,
        periodType = PeriodType.entries.firstOrNull { it.name == periodType },
        period = period,
        keywords = keywords
    )
}
