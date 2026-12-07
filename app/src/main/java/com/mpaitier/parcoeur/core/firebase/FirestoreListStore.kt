package com.mpaitier.parcoeur.core.firebase

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.snapshots
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.core.storage.ListStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer

private const val TAG = "FirestoreListStore"

// Field added to every document: the rules only let its owner read and write it
const val OWNER_ID_FIELD = "ownerId"

// The documents of the signed-in user in one Firestore collection, seen as a
// ListStore. The local data sources work on it without any change, as they
// did on SharedPreferences.
//
// Works offline: Firestore keeps a cache on the phone, the listener reads it
// and the writes wait there until the network comes back. That is also why
// the writes are not awaited: offline, their Task only ends once the server
// has them, which could take hours.
class FirestoreListStore<T>(
    private val collection: CollectionReference,
    private val serializer: KSerializer<T>,
    private val idOf: (T) -> String,
    private val session: UserSession,
    scope: CoroutineScope
) : ListStore<T> {
    private val state = MutableStateFlow<List<T>>(emptyList())

    override val items: StateFlow<List<T>> = state.asStateFlow()

    private val loadedState = MutableStateFlow(false)

    // true once the documents of the signed-in user have been received (from
    // the cache or the server); false while signed out or switching users
    val loaded: StateFlow<Boolean> = loadedState.asStateFlow()

    init {
        scope.launch {
            // A new user (or a sign out) stops the previous listener
            session.userId.collectLatest { userId ->
                state.value = emptyList()
                loadedState.value = false
                if (userId == null) return@collectLatest
                collection.whereEqualTo(OWNER_ID_FIELD, userId)
                    .snapshots()
                    // Refused reads, during a sign out for example: keep the last list
                    .catch { Log.w(TAG, "Listening to ${collection.path} failed", it) }
                    .collect { snapshot ->
                        state.value = snapshot.documents.mapNotNull { document ->
                            document.data?.let { serializer.fromFirestoreMap(it) }
                        }
                        loadedState.value = true
                    }
            }
        }
    }

    // Writes only the documents that changed, in one batch so that a reorder
    // of chapters is saved entirely or not at all
    override fun update(transform: (List<T>) -> List<T>) {
        val userId = session.currentUserId() ?: return
        val (before, after) = synchronized(this) {
            val before = state.value
            val after = transform(before)
            // Shown right away; the listener confirms it a moment later
            state.value = after
            before to after
        }

        val beforeById = before.associateBy(idOf)
        val afterIds = after.mapTo(HashSet(), idOf)
        val changed = after.filter { beforeById[idOf(it)] != it }
        val removed = before.filter { idOf(it) !in afterIds }
        if (changed.isEmpty() && removed.isEmpty()) return

        val batch = collection.firestore.batch()
        changed.forEach { item ->
            val data = serializer.toFirestoreMap(item) + (OWNER_ID_FIELD to userId)
            batch.set(collection.document(idOf(item)), data)
        }
        removed.forEach { batch.delete(collection.document(idOf(it))) }
        batch.commit().addOnFailureListener { Log.w(TAG, "Writing to ${collection.path} failed", it) }
    }
}
