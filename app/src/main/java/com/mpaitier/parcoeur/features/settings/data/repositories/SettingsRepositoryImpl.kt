package com.mpaitier.parcoeur.features.settings.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.settings.data.models.SettingsModel
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import com.mpaitier.parcoeur.features.settings.domain.repositories.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// The settings are a single item kept in a ListStore, saved on the phone only
class SettingsRepositoryImpl(private val store: ListStore<SettingsModel>) : SettingsRepository {
    override fun getSettings(): Flow<AppSettings> = store.items.map { items ->
        val model = items.firstOrNull() ?: SettingsModel()
        AppSettings(
            // An unknown theme is read as SYSTEM instead of crashing
            themeMode = ThemeMode.entries.firstOrNull { it.name == model.themeMode } ?: ThemeMode.SYSTEM,
            notificationsEnabled = model.notificationsEnabled,
            vibrationsEnabled = model.vibrationsEnabled
        )
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        update { it.copy(themeMode = themeMode.name) }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        update { it.copy(notificationsEnabled = enabled) }
    }

    override suspend fun setVibrationsEnabled(enabled: Boolean) {
        update { it.copy(vibrationsEnabled = enabled) }
    }

    private fun update(transform: (SettingsModel) -> SettingsModel) {
        store.update { items -> listOf(transform(items.firstOrNull() ?: SettingsModel())) }
    }
}
