package com.mpaitier.parcoeur.features.account.data.datasources

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.mpaitier.parcoeur.core.firebase.fromFirestoreMap
import com.mpaitier.parcoeur.core.firebase.toFirestoreMap
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.features.account.data.models.ProfileModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest

private const val TAG = "FirestoreProfile"

// One document per user, whose id is the user id: users/{userId}
class FirestoreProfileDataSource(private val users: CollectionReference, private val session: UserSession) :
    ProfileDataSource {

    override fun observeProfile(): Flow<ProfileModel?> = channelFlow {
        // A new user (or a sign out) stops the previous listener
        session.userId.collectLatest { userId ->
            if (userId == null) {
                send(null)
                return@collectLatest
            }
            users.document(userId)
                .snapshots()
                .catch { Log.w(TAG, "Listening to the profile failed", it) }
                .collect { snapshot -> send(snapshot.data?.let { ProfileModel.serializer().fromFirestoreMap(it) }) }
        }
    }

    // Only the server can tell that the document does not exist: the cache of a
    // new phone is empty too. A document saved on this phone counts at once.
    override fun observeMissing(): Flow<Boolean?> = channelFlow {
        session.userId.collectLatest { userId ->
            if (userId == null) {
                send(null)
                return@collectLatest
            }
            users.document(userId)
                .snapshots()
                .catch { Log.w(TAG, "Listening to the profile failed", it) }
                .collect { snapshot ->
                    send(
                        when {
                            snapshot.exists() -> false
                            snapshot.metadata.isFromCache -> null
                            else -> true
                        }
                    )
                }
        }
    }

    // Not awaited, like every write: it waits in the Firestore cache when offline
    override fun save(profile: ProfileModel) {
        val userId = session.currentUserId() ?: return
        users.document(userId)
            .set(ProfileModel.serializer().toFirestoreMap(profile), SetOptions.merge())
            .addOnFailureListener { Log.w(TAG, "Saving the profile failed", it) }
    }
}
