package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.AuthorProfile
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import java.text.Collator
import java.util.Locale

// The page of a user, built from what they share. Every entry of a user
// carries the same username, school and promo: the first one gives them.
class GetAuthorProfileUseCase(private val repository: LibraryRepository) {
    private val collator = Collator.getInstance(Locale.FRENCH)

    suspend operator fun invoke(ownerId: String): Result<AuthorProfile> =
        repository.getAuthorEntries(ownerId).map { entries ->
            val first = entries.firstOrNull { it.author.isNotBlank() } ?: entries.firstOrNull()
            AuthorProfile(
                ownerId = ownerId,
                username = first?.author.orEmpty(),
                school = first?.school.orEmpty(),
                promo = first?.promo.orEmpty(),
                courses = entries
                    .filter { it.type == LibraryItemType.COURSE }
                    .sortedWith(compareBy(collator) { it.title }),
                counts = entries.groupingBy { it.type }.eachCount()
            )
        }
}
