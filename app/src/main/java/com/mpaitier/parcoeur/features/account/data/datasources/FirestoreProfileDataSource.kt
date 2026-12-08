package com.mpaitier.parcoeur.features.account.data.datasources

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.mpaitier.parcoeur.core.firebase.OWNER_ID_FIELD
import com.mpaitier.parcoeur.core.firebase.fromFirestoreMap
import com.mpaitier.parcoeur.core.firebase.toFirestoreMap
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.features.account.data.models.ProfileModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.tasks.await

private const val TAG = "FirestoreProfile"

// One document per user, whose id is the user id: users/{userId}.
// Each username is reserved by a document usernames/{username} holding the
// id of its owner, so two users cannot get the same one.
class FirestoreProfileDataSource(
    private val firestore: FirebaseFirestore,
    usersCollection: String,
    usernamesCollection: String,
    private val session: UserSession
) : ProfileDataSource {
    private val users = firestore.collection(usersCollection)
    private val usernames = firestore.collection(usernamesCollection)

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
    override fun observeNeedsSetup(): Flow<Boolean?> = channelFlow {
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
                            snapshot.exists() -> snapshot.getString(ProfileModel.USERNAME_FIELD).isNullOrEmpty()
                            snapshot.metadata.isFromCache -> null
                            else -> true
                        }
                    )
                }
        }
    }

    // Not awaited, like every write: it waits in the Firestore cache when offline.
    // The username is left out, a merge keeps the one already saved.
    override fun save(profile: ProfileModel) {
        val userId = session.currentUserId() ?: return
        val fields = ProfileModel.serializer().toFirestoreMap(profile) - ProfileModel.USERNAME_FIELD
        users.document(userId)
            .set(fields, SetOptions.merge())
            .addOnFailureListener { Log.w(TAG, "Saving the profile failed", it) }
    }

    // A transaction needs the server: offline, it fails instead of reserving a
    // username that someone else may have taken in the meantime
    override suspend fun claimUsername(username: String): Boolean {
        val userId = checkNotNull(session.currentUserId()) { "No signed-in user" }
        val reservation = usernames.document(username)
        val profile = users.document(userId)
        return firestore.runTransaction { transaction ->
            val owner = transaction.get(reservation).getString(OWNER_ID_FIELD)
            val previous = transaction.get(profile).getString(ProfileModel.USERNAME_FIELD).orEmpty()
            when {
                owner != null && owner != userId -> false

                previous == username -> true

                else -> {
                    if (previous.isNotEmpty()) transaction.delete(usernames.document(previous))
                    transaction.set(reservation, mapOf(OWNER_ID_FIELD to userId))
                    transaction.set(profile, mapOf(ProfileModel.USERNAME_FIELD to username), SetOptions.merge())
                    true
                }
            }
        }.await()
    }
}
