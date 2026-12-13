package com.mpaitier.parcoeur.features.moderation.data.datasources

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.mpaitier.parcoeur.core.session.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest

private const val TAG = "FirestoreTerms"

// The accepted version is a field of the profile document users/{userId},
// next to the username. The profile saves never write it: they merge only
// their own fields.
class FirestoreTermsDataSource(
    firestore: FirebaseFirestore,
    usersCollection: String,
    private val session: UserSession,
    private val clock: () -> Long = System::currentTimeMillis
) : TermsDataSource {
    private val users = firestore.collection(usersCollection)

    // Same reading as the profile step: only the server can tell that the
    // document does not exist, the cache of a new phone is empty too
    override fun observeAcceptedVersion(): Flow<Int?> = channelFlow {
        session.userId.collectLatest { userId ->
            if (userId == null) {
                send(null)
                return@collectLatest
            }
            users.document(userId)
                .snapshots()
                .catch { Log.w(TAG, "Listening to the terms acceptance failed", it) }
                .collect { snapshot ->
                    send(
                        when {
                            snapshot.exists() -> snapshot.getLong(TERMS_VERSION_FIELD)?.toInt() ?: 0
                            snapshot.metadata.isFromCache -> null
                            else -> 0
                        }
                    )
                }
        }
    }

    // Not awaited, like every write: offline, it waits in the Firestore cache
    // and the listener above already sees it
    override fun accept(version: Int) {
        val userId = session.currentUserId() ?: return
        val fields = mapOf(TERMS_VERSION_FIELD to version, TERMS_ACCEPTED_AT_FIELD to clock())
        users.document(userId)
            .set(fields, SetOptions.merge())
            .addOnFailureListener { Log.w(TAG, "Saving the terms acceptance failed", it) }
    }

    private companion object {
        const val TERMS_VERSION_FIELD = "termsVersion"
        const val TERMS_ACCEPTED_AT_FIELD = "termsAcceptedAt"
    }
}
