package com.mpaitier.parcoeur.features.changelog.domain.usecases

import com.mpaitier.parcoeur.features.changelog.domain.repositories.NewsAnnouncementRepository

// The versions that open a window pointing to the "Nouveautés" tab of the
// settings. Only 0.5.0-beta.2, the first version with the tab.
val ANNOUNCED_VERSIONS = setOf("0.5.0-beta.2")

// Whether the installed version announces its news and the window was not
// shown yet on this phone
class ShouldAnnounceNewsUseCase(
    private val repository: NewsAnnouncementRepository,
    private val installedVersion: String,
    private val announcedVersions: Set<String> = ANNOUNCED_VERSIONS
) {
    operator fun invoke(): Boolean =
        installedVersion in announcedVersions && repository.lastAnnouncedVersion() != installedVersion
}

// The window is closed, by either of its buttons: it does not come back
class MarkNewsAnnouncedUseCase(
    private val repository: NewsAnnouncementRepository,
    private val installedVersion: String
) {
    operator fun invoke() = repository.setLastAnnouncedVersion(installedVersion)
}
