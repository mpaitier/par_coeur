package com.mpaitier.parcoeur.features.flashcard.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardSortModel
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardSortRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// A single item kept in a ListStore, saved on the phone only
class FlashcardSortRepositoryImpl(private val store: ListStore<FlashcardSortModel>) : FlashcardSortRepository {
    override fun getSort(): Flow<FlashcardSort> = store.items.map { items ->
        val model = items.firstOrNull() ?: return@map FlashcardSort()
        // An unknown order is read as the default sort instead of crashing
        FlashcardSortOrder.entries.firstOrNull { it.name == model.order }
            ?.let { FlashcardSort(it, model.ascending) }
            ?: FlashcardSort()
    }

    override suspend fun setSort(sort: FlashcardSort) {
        store.update { listOf(FlashcardSortModel(sort.order.name, sort.ascending)) }
    }
}
