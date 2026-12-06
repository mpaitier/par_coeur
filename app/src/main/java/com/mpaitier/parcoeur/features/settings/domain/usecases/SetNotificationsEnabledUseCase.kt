package com.mpaitier.parcoeur.features.settings.domain.usecases

import com.mpaitier.parcoeur.features.settings.domain.repositories.SettingsRepository

class SetNotificationsEnabledUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.setNotificationsEnabled(enabled)
    }
}
