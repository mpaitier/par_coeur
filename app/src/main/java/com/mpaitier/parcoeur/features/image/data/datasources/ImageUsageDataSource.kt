package com.mpaitier.parcoeur.features.image.data.datasources

import com.mpaitier.parcoeur.features.image.data.models.ImageUsageModel
import kotlinx.coroutines.flow.Flow

// The last week during which the signed-in user sent images
interface ImageUsageDataSource {
    fun observe(): Flow<ImageUsageModel>

    // Adds count to the week already saved, or replaces it by a new week
    fun add(week: String, count: Int, isNewWeek: Boolean)
}
