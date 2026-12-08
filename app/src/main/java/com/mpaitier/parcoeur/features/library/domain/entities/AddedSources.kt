package com.mpaitier.parcoeur.features.library.domain.entities

// Ids of the library items the user already copied, read from the sourceId of
// their courses, chapters, definitions and flashcards. A course copied whole
// brings its chapters, definitions and flashcards with it.
data class AddedSources(
    val courseIds: Set<String> = emptySet(),
    val chapterIds: Set<String> = emptySet(),
    val definitionIds: Set<String> = emptySet(),
    val flashcardIds: Set<String> = emptySet()
) {
    operator fun contains(entry: LibraryEntry): Boolean = when (entry.type) {
        LibraryItemType.COURSE -> entry.itemId in courseIds
        LibraryItemType.CHAPTER -> entry.itemId in chapterIds
        LibraryItemType.DEFINITION -> entry.itemId in definitionIds
        LibraryItemType.FLASHCARD -> entry.itemId in flashcardIds
    }
}
