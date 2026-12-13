package com.mpaitier.parcoeur.features.library.domain.entities

// What one user shares, as their page shows it. The username, school and promo
// come from their library entries: the profiles themselves stay private.
data class AuthorProfile(
    val ownerId: String,
    val username: String,
    val school: String,
    val promo: String,
    // Shared courses, sorted by name: every shared item sits in one of them
    val courses: List<LibraryEntry>,
    // Number of shared items of each type
    val counts: Map<LibraryItemType, Int>
) {
    val isEmpty: Boolean get() = courses.isEmpty()

    fun count(type: LibraryItemType): Int = counts[type] ?: 0
}
