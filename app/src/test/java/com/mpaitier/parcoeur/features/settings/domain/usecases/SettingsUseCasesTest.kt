package com.mpaitier.parcoeur.features.settings.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.settings.data.repositories.SettingsRepositoryImpl
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsUseCasesTest {
    private val repository = SettingsRepositoryImpl(InMemoryListStore())
    private val getSettings = GetSettingsUseCase(repository)
    private val setThemeMode = SetThemeModeUseCase(repository)
    private val setNotificationsEnabled = SetNotificationsEnabledUseCase(repository)
    private val setVibrationsEnabled = SetVibrationsEnabledUseCase(repository)

    @Test
    fun `default settings follow the phone theme with notifications on`() = runTest {
        assertEquals(AppSettings(ThemeMode.SYSTEM, notificationsEnabled = true), getSettings().first())
    }

    @Test
    fun `each setting changes without touching the other`() = runTest {
        setThemeMode(ThemeMode.DARK)
        setNotificationsEnabled(false)

        assertEquals(AppSettings(ThemeMode.DARK, notificationsEnabled = false), getSettings().first())
    }

    @Test
    fun `vibrations are on by default and can be turned off alone`() = runTest {
        assertEquals(true, getSettings().first().vibrationsEnabled)

        setVibrationsEnabled(false)

        assertEquals(
            AppSettings(ThemeMode.SYSTEM, notificationsEnabled = true, vibrationsEnabled = false),
            getSettings().first()
        )
    }
}
