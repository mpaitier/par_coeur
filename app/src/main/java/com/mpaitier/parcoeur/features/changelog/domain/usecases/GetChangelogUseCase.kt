package com.mpaitier.parcoeur.features.changelog.domain.usecases

import com.mpaitier.parcoeur.features.changelog.domain.entities.ChangelogRelease
import com.mpaitier.parcoeur.features.changelog.domain.repositories.ChangelogRepository

// The versions to show in the settings. What is not published yet only shows
// in the builds made to test the app (showUnreleased), never to the users.
class GetChangelogUseCase(
    private val repository: ChangelogRepository,
    private val showUnreleased: Boolean,
    private val parse: ParseChangelogUseCase = ParseChangelogUseCase()
) {
    // null when the changelog cannot be read
    suspend operator fun invoke(): List<ChangelogRelease>? = repository.read()?.let { text ->
        parse(text).filter { showUnreleased || !it.isUnreleased }.filter { it.body.isNotBlank() }
    }
}
