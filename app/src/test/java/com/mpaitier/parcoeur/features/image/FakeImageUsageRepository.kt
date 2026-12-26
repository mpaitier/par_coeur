package com.mpaitier.parcoeur.features.image

import com.mpaitier.parcoeur.features.image.domain.repositories.ImageUsageRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeImageUsageRepository(sent: Int = 0) : ImageUsageRepository {
    override val sentThisWeek = MutableStateFlow(sent)

    override suspend fun recordSent(count: Int) {
        sentThisWeek.value += count
    }
}
