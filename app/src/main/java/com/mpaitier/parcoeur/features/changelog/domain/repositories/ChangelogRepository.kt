package com.mpaitier.parcoeur.features.changelog.domain.repositories

// The CHANGELOG.md of the repository, copied into the app when it is built
interface ChangelogRepository {
    // null when it cannot be read
    suspend fun read(): String?
}
