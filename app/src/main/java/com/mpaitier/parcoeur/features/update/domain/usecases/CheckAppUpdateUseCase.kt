package com.mpaitier.parcoeur.features.update.domain.usecases

import com.mpaitier.parcoeur.features.update.domain.entities.AppVersionInfo
import com.mpaitier.parcoeur.features.update.domain.entities.UpdateStatus
import com.mpaitier.parcoeur.features.update.domain.repositories.AppVersionRepository

// Compares the installed version (versionCode of the app) with what the
// server says. Below minVersionCode the update is required: the rules of
// Firestore changed in a way this version cannot follow. Below
// latestVersionCode it is only offered.
class CheckAppUpdateUseCase(private val repository: AppVersionRepository, private val currentVersionCode: Int) {
    suspend operator fun invoke(): UpdateStatus =
        repository.getVersionInfo()?.let { updateStatusOf(currentVersionCode, it) } ?: UpdateStatus.Unknown
}

fun updateStatusOf(currentVersionCode: Int, info: AppVersionInfo): UpdateStatus = when {
    currentVersionCode < info.minVersionCode -> UpdateStatus.Required(info.latestVersionName, info.updateUrl)
    currentVersionCode < info.latestVersionCode -> UpdateStatus.Available(info.latestVersionName, info.updateUrl)
    else -> UpdateStatus.UpToDate
}
