package com.mpaitier.parcoeur.features.settings.domain.usecases

import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.repositories.SettingsRepository
import kotlinx.coroutines.flow.Flow

class GetSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repository.getSettings()
}
