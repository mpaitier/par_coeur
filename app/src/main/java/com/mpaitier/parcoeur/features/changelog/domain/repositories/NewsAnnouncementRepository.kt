package com.mpaitier.parcoeur.features.changelog.domain.repositories

// The last version whose news window was shown on this phone
interface NewsAnnouncementRepository {
    fun lastAnnouncedVersion(): String?

    fun setLastAnnouncedVersion(version: String)
}
