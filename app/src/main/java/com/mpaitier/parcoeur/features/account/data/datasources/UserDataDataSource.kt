package com.mpaitier.parcoeur.features.account.data.datasources

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.mpaitier.parcoeur.core.firebase.OWNER_ID_FIELD
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

// Firestore allows 500 writes per batch
private const val BATCH_SIZE = 450

// Deletes every document of the signed-in user
class UserDataDataSource(
    private val firestore: FirebaseFirestore,
    private val session: UserSession,
    // Collections whose documents carry an ownerId
    private val ownedCollections: List<String>,
    // Collection of the profiles, one document per user id
    private val usersCollection: String
) {
    // The documents are read from the server (Source.SERVER): offline, this
    // fails right away instead of deleting only what the cache knows
    suspend fun deleteAll() {
        val userId = checkNotNull(session.currentUserId()) { "No signed-in user" }
        try {
            val documents = ownedCollections.flatMap { collection ->
                firestore.collection(collection)
                    .whereEqualTo(OWNER_ID_FIELD, userId)
                    .get(Source.SERVER)
                    .await()
                    .documents
                    .map { it.reference }
            } + firestore.collection(usersCollection).document(userId)

            documents.chunked(BATCH_SIZE).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AuthException(e.toAuthError(), e)
        }
    }
}

private fun Exception.toAuthError(): AuthError = when {
    this is FirebaseNetworkException -> AuthError.NETWORK
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE -> AuthError.NETWORK
    else -> AuthError.UNKNOWN
}
