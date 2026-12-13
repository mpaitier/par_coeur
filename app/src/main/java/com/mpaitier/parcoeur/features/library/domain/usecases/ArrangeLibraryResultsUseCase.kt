package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryResult
import com.mpaitier.parcoeur.features.library.domain.entities.LibrarySearchResults

// Splits the entries found for query between those matching by their own
// fields and those found through the name of their course or chapter. In
// each group, items the user does not have yet come first, then those already
// copied, each sorted by title. onlyNotAdded drops the copied ones, and the
// items shared by a blocked author never show.
class ArrangeLibraryResultsUseCase {
    operator fun invoke(
        entries: List<LibraryEntry>,
        query: String,
        added: AddedSources,
        onlyNotAdded: Boolean,
        blockedUserIds: Set<String> = emptySet()
    ): LibrarySearchResults {
        val tokens = searchTokens(query)
        val (direct, related) = entries
            .filterNot { it.ownerId in blockedUserIds }
            .map { LibraryResult(entry = it, alreadyAdded = it in added) }
            .filterNot { onlyNotAdded && it.alreadyAdded }
            .sortedWith(compareBy({ it.alreadyAdded }, { it.entry.title.lowercase() }))
            .partition { result -> matchesItself(result.entry, tokens) }
        return LibrarySearchResults(direct = direct, related = related)
    }

    // The keywords of the entry without those of its course and chapter names
    private fun matchesItself(entry: LibraryEntry, tokens: List<String>): Boolean {
        val ownKeywords = libraryKeywords(
            listOf(entry.title, entry.school, entry.promo, entry.author) + entry.teachers
        ).toSet()
        return tokens.all { it in ownKeywords }
    }
}
