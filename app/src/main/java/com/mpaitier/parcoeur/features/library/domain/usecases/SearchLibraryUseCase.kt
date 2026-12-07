package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository

// Courses first, then chapters, then definitions, each sorted by title.
// type keeps only one kind of item; null keeps them all.
class SearchLibraryUseCase(private val repository: LibraryRepository) {
    suspend operator fun invoke(query: String, type: LibraryItemType? = null): Result<List<LibraryEntry>> {
        val tokens = searchTokens(query)
        if (tokens.isEmpty()) return Result.success(emptyList())
        return repository.search(tokens).map { entries ->
            entries
                .filter { type == null || it.type == type }
                .sortedWith(compareBy({ it.type.ordinal }, { it.title.lowercase() }))
        }
    }
}
