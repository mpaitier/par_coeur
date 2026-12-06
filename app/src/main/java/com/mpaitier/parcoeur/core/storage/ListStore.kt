package com.mpaitier.parcoeur.core.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// A list of items that can be observed and updated.
// The local data sources only depend on this interface, so the same code runs
// on SharedPreferences in the app and in memory in unit tests.
interface ListStore<T> {
    val items: StateFlow<List<T>>

    fun update(transform: (List<T>) -> List<T>)
}

class InMemoryListStore<T>(initialItems: List<T> = emptyList()) : ListStore<T> {
    private val state = MutableStateFlow(initialItems)

    override val items: StateFlow<List<T>> = state.asStateFlow()

    override fun update(transform: (List<T>) -> List<T>) {
        state.update(transform)
    }
}
