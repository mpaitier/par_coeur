package com.mpaitier.parcoeur.features.image.data.repositories

import com.mpaitier.parcoeur.features.image.data.datasources.ImageCompressor
import com.mpaitier.parcoeur.features.image.data.datasources.StorageImageDataSource
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import kotlin.coroutines.cancellation.CancellationException

class ImageRepositoryImpl(private val compressor: ImageCompressor, private val dataSource: StorageImageDataSource) :
    ImageRepository {
    override suspend fun upload(uri: String): ElementImage {
        val bytes = compressor.compress(uri) ?: throw ImageException(ImageError.UNREADABLE)
        val file = storageCall { dataSource.upload(bytes) }
        return ElementImage(url = file.downloadUrl, origin = ImageOrigin.UPLOAD, storagePath = file.path)
    }

    override suspend fun copy(image: ElementImage): ElementImage {
        val file = storageCall { dataSource.upload(dataSource.download(image.storagePath)) }
        return ElementImage(url = file.downloadUrl, origin = ImageOrigin.COPY, storagePath = file.path)
    }

    override suspend fun delete(image: ElementImage) {
        if (image.isStored) storageCall { dataSource.delete(image.storagePath) }
    }

    override suspend fun deleteUnused(usedPaths: Set<String>, minAgeMillis: Long) {
        storageCall {
            // The age is asked for the unused files only
            dataSource.listFiles()
                .filter { it !in usedPaths && dataSource.isOlderThan(it, minAgeMillis) }
                .forEach { dataSource.delete(it) }
        }
    }
}

// Every Storage error becomes an ImageException; offline, the calls stop
// after a short retry time (set on the FirebaseStorage instance)
private suspend fun <T> storageCall(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: ImageException) {
    throw e
} catch (e: Exception) {
    throw ImageException(ImageError.NETWORK, e)
}
