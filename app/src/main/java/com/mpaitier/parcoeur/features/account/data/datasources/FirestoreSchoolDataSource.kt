package com.mpaitier.parcoeur.features.account.data.datasources

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.snapshots
import java.text.Normalizer
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val TAG = "FirestoreSchools"
private const val NAME = "name"

// One document per school: schools/{key} with its name as typed the first time.
// The key ignores case, accents and punctuation, so "ISEN Nantes" and
// "isen-nantes" are the same school. Every signed-in user reads the list.
class FirestoreSchoolDataSource(private val schools: CollectionReference) : SchoolDataSource {
    override fun observeSchools(): Flow<List<String>> = schools.snapshots()
        .map { snapshot -> snapshot.documents.mapNotNull { it.getString(NAME) } }
        .catch {
            Log.w(TAG, "Listening to the schools failed", it)
            emit(emptyList())
        }

    // Not awaited, like every write. An existing school keeps its first spelling.
    override fun add(name: String) {
        val key = schoolKey(name)
        if (key.isEmpty()) return
        val document = schools.document(key)
        document.get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    document.set(mapOf(NAME to name))
                        .addOnFailureListener { Log.w(TAG, "Adding the school failed", it) }
                }
            }
            .addOnFailureListener { Log.w(TAG, "Reading the school failed", it) }
    }
}

private val accents = "\\p{Mn}+".toRegex()
private val separators = "[^a-z0-9]+".toRegex()

internal fun schoolKey(name: String): String =
    Normalizer.normalize(name.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(accents, "")
        .replace(separators, "-")
        .trim('-')
