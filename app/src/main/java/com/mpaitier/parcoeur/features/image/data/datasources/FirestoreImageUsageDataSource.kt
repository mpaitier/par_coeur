package com.mpaitier.parcoeur.features.image.data.datasources

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.features.image.data.models.ImageUsageModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map

private const val TAG = "FirestoreImageUsage"

// Two fields of the profile document users/{userId}, next to the accepted
// terms. The other saves of this document never write them: they merge only
// their own fields.
class FirestoreImageUsageDataSource(
    firestore: FirebaseFirestore,
    usersCollection: String,
    private val session: UserSession
) : ImageUsageDataSource {
    private val users = firestore.collection(usersCollection)

    override fun observe(): Flow<ImageUsageModel> = channelFlow {
        session.userId.collectLatest { userId ->
            if (userId == null) {
                send(ImageUsageModel())
                return@collectLatest
            }
            users.document(userId)
                .snapshots()
                .map { snapshot ->
                    ImageUsageModel(
                        week = snapshot.getString(WEEK_FIELD).orEmpty(),
                        count = snapshot.getLong(COUNT_FIELD)?.toInt() ?: 0
                    )
                }
                .catch { error ->
                    Log.w(TAG, "Listening to the images sent failed", error)
                    emit(ImageUsageModel())
                }
                .collect { send(it) }
        }
    }

    // Not awaited, like every write. The increment adds up the images sent at
    // the same time from two devices.
    override fun add(week: String, count: Int, isNewWeek: Boolean) {
        val userId = session.currentUserId() ?: return
        val total: Any = if (isNewWeek) count else FieldValue.increment(count.toLong())
        users.document(userId)
            .set(mapOf(WEEK_FIELD to week, COUNT_FIELD to total), SetOptions.merge())
            .addOnFailureListener { Log.w(TAG, "Saving the images sent failed", it) }
    }

    private companion object {
        const val WEEK_FIELD = "imageWeek"
        const val COUNT_FIELD = "imageWeekCount"
    }
}
