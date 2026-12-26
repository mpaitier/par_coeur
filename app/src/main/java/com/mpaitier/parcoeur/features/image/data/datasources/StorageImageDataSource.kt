package com.mpaitier.parcoeur.features.image.data.datasources

import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.mpaitier.parcoeur.core.session.UserSession
import java.util.UUID
import kotlinx.coroutines.tasks.await

// A file sent to Firebase Storage: its path and the address to display it
data class StoredFile(val path: String, val downloadUrl: String)

// Files of the users in Firebase Storage, one folder per user:
// images/{userId}/{fileId}.jpg. The rules let only the owner write in their
// folder, and every signed-in user read, to copy from the library.
// storage is only asked for on the first call: a project without Storage
// makes the calls fail, not the launch of the app.
class StorageImageDataSource(
    private val storage: () -> FirebaseStorage,
    private val session: UserSession,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend fun upload(bytes: ByteArray): StoredFile {
        val userId = checkNotNull(session.currentUserId()) { "No signed-in user" }
        val reference = storage().reference.child("$ROOT/$userId/${UUID.randomUUID()}.jpg")
        val metadata = StorageMetadata.Builder().setContentType(JPEG_TYPE).build()
        reference.putBytes(bytes, metadata).await()
        val downloadUrl = reference.downloadUrl.await().toString()
        return StoredFile(path = reference.path.removePrefix("/"), downloadUrl = downloadUrl)
    }

    suspend fun download(path: String): ByteArray = storage().reference.child(path).getBytes(MAX_DOWNLOAD_BYTES).await()

    suspend fun delete(path: String) {
        storage().reference.child(path).delete().await()
    }

    // Paths of the files of the user
    suspend fun listFiles(): List<String> {
        val userId = session.currentUserId() ?: return emptyList()
        val files = storage().reference.child("$ROOT/$userId").listAll().await().items
        return files.map { it.path.removePrefix("/") }
    }

    // One more call to Storage for each file
    suspend fun isOlderThan(path: String, minAgeMillis: Long): Boolean {
        val metadata = storage().reference.child(path).metadata.await()
        return metadata.creationTimeMillis < clock() - minAgeMillis
    }

    // Every file of the user, when their account is deleted
    suspend fun deleteAll() {
        val userId = session.currentUserId() ?: return
        storage().reference.child("$ROOT/$userId").listAll().await().items.forEach { it.delete().await() }
    }

    private companion object {
        const val ROOT = "images"
        const val JPEG_TYPE = "image/jpeg"

        // Same limit as the rules
        const val MAX_DOWNLOAD_BYTES = 2L * 1024 * 1024
    }
}
