package com.mpaitier.parcoeur.features.color.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.color.domain.repositories.RecentColorRepository
import kotlinx.coroutines.flow.Flow

// Saved on the phone only: recent colors are a device preference, not shared data
class RecentColorRepositoryImpl(private val store: ListStore<Int>) : RecentColorRepository {
    override fun getRecentColors(): Flow<List<Int>> = store.items

    override suspend fun setRecentColors(colors: List<Int>) {
        store.update { colors }
    }
}
