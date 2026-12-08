package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository

// The shared items of one kind matching every word of the query, in no
// particular order: ArrangeLibraryResultsUseCase sorts them
class SearchLibraryUseCase(private val repository: LibraryRepository) {
    suspend operator fun invoke(query: String, type: LibraryItemType): Result<List<LibraryEntry>> {
        val tokens = searchTokens(query)
        if (tokens.isEmpty()) return Result.success(emptyList())
        return repository.search(tokens).map { entries -> entries.filter { it.type == type } }
    }
}
