package com.mpaitier.parcoeur.core.firebase

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull

// Conversion between the @Serializable models and the maps Firestore reads and writes.
// The models stay the same as with SharedPreferences: kotlinx.serialization
// describes them, Firestore only sees maps of strings, numbers, booleans and lists.
// No Firebase class here, so this file is tested on the JVM.

// Same rules as SharedPreferencesListStore: unknown fields (ownerId...) are
// ignored and missing ones take their default value
private val firestoreJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun <T> KSerializer<T>.toFirestoreMap(item: T): Map<String, Any?> =
    firestoreJson.encodeToJsonElement(this, item).jsonObject.mapValues { it.value.toFirestoreValue() }

// null when the document does not match the model (corrupted data), like
// SharedPreferencesListStore which ignores an unreadable value
fun <T> KSerializer<T>.fromFirestoreMap(data: Map<String, Any?>): T? =
    runCatching { firestoreJson.decodeFromJsonElement(this, data.toJsonElement()) }.getOrNull()

private fun JsonElement.toFirestoreValue(): Any? = when (this) {
    JsonNull -> null

    is JsonPrimitive -> when {
        isString -> content
        booleanOrNull != null -> booleanOrNull
        longOrNull != null -> longOrNull
        else -> content.toDouble()
    }

    is JsonArray -> map { it.toFirestoreValue() }

    is JsonObject -> mapValues { it.value.toFirestoreValue() }
}

private fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull

    is String -> JsonPrimitive(this)

    is Boolean -> JsonPrimitive(this)

    is Number -> JsonPrimitive(this)

    is List<*> -> JsonArray(map { it.toJsonElement() })

    is Map<*, *> -> JsonObject(entries.associate { (key, value) -> key.toString() to value.toJsonElement() })

    // Types the models never use (timestamps, references...)
    else -> JsonPrimitive(toString())
}
