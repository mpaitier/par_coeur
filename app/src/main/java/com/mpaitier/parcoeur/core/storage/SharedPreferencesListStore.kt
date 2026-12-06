package com.mpaitier.parcoeur.core.storage

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

// Unknown fields are ignored and missing ones take their default value,
// so data saved by an older version of the app can still be read
private val storeJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

// Keeps a list in memory and saves it as JSON under one SharedPreferences key after each change.
// defaultItems is used when nothing has been saved yet (first launch).
class SharedPreferencesListStore<T>(
    private val preferences: SharedPreferences,
    private val key: String,
    serializer: KSerializer<T>,
    defaultItems: List<T> = emptyList()
) : ListStore<T> {
    private val listSerializer = ListSerializer(serializer)
    private val state = MutableStateFlow(read() ?: defaultItems)

    override val items: StateFlow<List<T>> = state.asStateFlow()

    override fun update(transform: (List<T>) -> List<T>) {
        val newItems = state.updateAndGet(transform)
        preferences.edit { putString(key, storeJson.encodeToString(listSerializer, newItems)) }
    }

    // A corrupted value is ignored rather than crashing the app
    private fun read(): List<T>? = preferences.getString(key, null)?.let { json ->
        runCatching { storeJson.decodeFromString(listSerializer, json) }.getOrNull()
    }
}
