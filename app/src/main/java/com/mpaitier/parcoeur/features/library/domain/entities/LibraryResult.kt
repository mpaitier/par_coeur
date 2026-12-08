package com.mpaitier.parcoeur.features.library.domain.entities

// A search result and whether the user already has a copy of it
data class LibraryResult(val entry: LibraryEntry, val alreadyAdded: Boolean)

// direct: the item itself matches the search (its title, teachers, author,
// school or promo). related: only the course or the chapter containing it
// matches, like the chapters of "Semi-conducteurs" for a search on "semi".
data class LibrarySearchResults(
    val direct: List<LibraryResult> = emptyList(),
    val related: List<LibraryResult> = emptyList()
) {
    val isEmpty: Boolean get() = direct.isEmpty() && related.isEmpty()
}
