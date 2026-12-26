package com.mpaitier.parcoeur.features.image.domain.repositories

import kotlinx.coroutines.flow.Flow

// How many images the user sent from their device this week, whichever
// device or website they used. Starts again from 0 every Monday.
interface ImageUsageRepository {
    val sentThisWeek: Flow<Int>

    suspend fun recordSent(count: Int)
}
