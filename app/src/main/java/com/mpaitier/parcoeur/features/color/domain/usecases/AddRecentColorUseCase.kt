package com.mpaitier.parcoeur.features.color.domain.usecases

import com.mpaitier.parcoeur.features.color.domain.repositories.RecentColorRepository
import kotlinx.coroutines.flow.first

// Puts a color first in the recent colors. A color already present moves to the front,
// and only the 12 most recent are kept.
class AddRecentColorUseCase(private val repository: RecentColorRepository) {
    suspend operator fun invoke(color: Int) {
        val current = repository.getRecentColors().first()
        repository.setRecentColors((listOf(color) + current.filterNot { it == color }).take(MAX_RECENT_COLORS))
    }

    companion object {
        const val MAX_RECENT_COLORS = 12
    }
}
