package com.mpaitier.parcoeur.core.storage

import android.content.SharedPreferences
import androidx.core.content.edit

// Positions of the floating buttons, kept when the app is closed.
// Saved as "KEY:SIDE:HEIGHT;..." under one SharedPreferences key; the shared
// components turn these strings into positions.
class FloatingButtonsStore(private val preferences: SharedPreferences) {
    fun load(): Map<String, Pair<String, Float>> = preferences.getString(KEY, null)
        .orEmpty()
        .split(ENTRY_SEPARATOR)
        .mapNotNull { entry ->
            val parts = entry.split(FIELD_SEPARATOR)
            val height = parts.getOrNull(2)?.toFloatOrNull() ?: return@mapNotNull null
            parts[0] to (parts[1] to height)
        }
        .toMap()

    fun save(positions: Map<String, Pair<String, Float>>) {
        val value = positions.entries.joinToString(ENTRY_SEPARATOR) { (key, position) ->
            listOf(key, position.first, position.second.toString()).joinToString(FIELD_SEPARATOR)
        }
        preferences.edit { putString(KEY, value) }
    }

    private companion object {
        const val KEY = "floating_buttons"
        const val ENTRY_SEPARATOR = ";"
        const val FIELD_SEPARATOR = ":"
    }
}
