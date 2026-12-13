package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.AuthorSummary
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import java.text.Collator
import java.util.Locale

// Users whose username matches every word of the query, sorted by username.
// They are found through what they share: a user who shares nothing has no
// page to open, so they are not listed.
class SearchAuthorsUseCase(private val repository: LibraryRepository) {
    private val collator = Collator.getInstance(Locale.FRENCH)

    suspend operator fun invoke(query: String): Result<List<AuthorSummary>> {
        val tokens = searchTokens(query)
        if (tokens.isEmpty()) return Result.success(emptyList())
        return repository.search(tokens).map { entries ->
            entries
                .filter { it.ownerId.isNotBlank() && libraryKeywords(listOf(it.author)).containsAll(tokens) }
                .groupBy { it.ownerId }
                .map { (ownerId, own) ->
                    val entry = own.first()
                    AuthorSummary(ownerId, username = entry.author, school = entry.school, promo = entry.promo)
                }
                .sortedWith(compareBy(collator) { it.username })
        }
    }
}
