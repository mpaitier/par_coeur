package com.mpaitier.parcoeur.features.color.domain.repositories

import kotlinx.coroutines.flow.Flow

// Last colors used in the app (ARGB), most recent first
interface RecentColorRepository {
    fun getRecentColors(): Flow<List<Int>>

    suspend fun setRecentColors(colors: List<Int>)
}
