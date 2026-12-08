package com.mpaitier.parcoeur.features.settings.domain.repositories

import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettings(): Flow<AppSettings>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setNotificationsEnabled(enabled: Boolean)

    suspend fun setVibrationsEnabled(enabled: Boolean)
}
