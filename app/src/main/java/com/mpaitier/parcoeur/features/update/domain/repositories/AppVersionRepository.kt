package com.mpaitier.parcoeur.features.update.domain.repositories

import com.mpaitier.parcoeur.features.update.domain.entities.AppVersionInfo

interface AppVersionRepository {
    // null when neither the server nor the cache can tell
    suspend fun getVersionInfo(): AppVersionInfo?
}
