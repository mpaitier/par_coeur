package com.mpaitier.parcoeur.features.library.domain.entities

// Ids of the library items the user already copied, read from the sourceId of
// their courses, chapters and definitions. A course copied whole brings its
// chapters and definitions with it.
data class AddedSources(
    val courseIds: Set<String> = emptySet(),
    val chapterIds: Set<String> = emptySet(),
    val definitionIds: Set<String> = emptySet()
) {
    operator fun contains(entry: LibraryEntry): Boolean = when (entry.type) {
        LibraryItemType.COURSE -> entry.itemId in courseIds
        LibraryItemType.CHAPTER -> entry.itemId in chapterIds
        LibraryItemType.DEFINITION -> entry.itemId in definitionIds
    }
}
