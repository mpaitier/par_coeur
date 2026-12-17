package com.mpaitier.parcoeur.features.update.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.mpaitier.parcoeur.features.update.domain.entities.AppVersionInfo
import com.mpaitier.parcoeur.features.update.domain.repositories.AppVersionRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

// Store page of the app, used when the document gives no address
const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.mpaitier.parcoeur"

// Beyond this time without an answer, the app opens without knowing
private const val TIMEOUT_MS = 10_000L

// Reads config/app, written by hand in the Firebase console (see
// docs/versions.md). Offline, Firestore answers from its cache: a required
// update already seen keeps blocking the app.
class AppVersionRepositoryImpl(private val firestore: FirebaseFirestore, private val collection: String) :
    AppVersionRepository {
    override suspend fun getVersionInfo(): AppVersionInfo? = try {
        val document = withTimeoutOrNull(TIMEOUT_MS) {
            firestore.collection(collection).document(DOCUMENT).get().await()
        }
        document?.takeIf { it.exists() }?.let {
            AppVersionInfo(
                latestVersionCode = it.getLong(LATEST_VERSION_CODE)?.toInt() ?: 0,
                latestVersionName = it.getString(LATEST_VERSION_NAME).orEmpty(),
                minVersionCode = it.getLong(MIN_VERSION_CODE)?.toInt() ?: 0,
                updateUrl = it.getString(UPDATE_URL)?.takeIf { url -> url.startsWith("https://") } ?: PLAY_STORE_URL
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: FirebaseFirestoreException) {
        null
    }

    private companion object {
        const val DOCUMENT = "app"
        const val LATEST_VERSION_CODE = "latestVersionCode"
        const val LATEST_VERSION_NAME = "latestVersionName"
        const val MIN_VERSION_CODE = "minVersionCode"
        const val UPDATE_URL = "updateUrl"
    }
}
