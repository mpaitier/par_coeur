package com.mpaitier.parcoeur.features.color.domain.usecases

import com.mpaitier.parcoeur.features.color.domain.repositories.RecentColorRepository
import kotlinx.coroutines.flow.Flow

class GetRecentColorsUseCase(private val repository: RecentColorRepository) {
    operator fun invoke(): Flow<List<Int>> = repository.getRecentColors()
}
