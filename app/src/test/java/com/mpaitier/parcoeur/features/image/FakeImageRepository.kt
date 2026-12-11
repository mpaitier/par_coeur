package com.mpaitier.parcoeur.features.image

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository

// Files kept in a set. failingUris fail to upload, failCopies makes every copy fail.
class FakeImageRepository(private val failingUris: Set<String> = emptySet(), private val failCopies: Boolean = false) :
    ImageRepository {
    val files = mutableSetOf<String>()
    val deleted = mutableListOf<String>()
    var lastUsedPaths: Set<String>? = null
    private var next = 0

    override suspend fun upload(uri: String): ElementImage {
        if (uri in failingUris) throw ImageException(ImageError.NETWORK)
        val path = "images/me/${next++}.jpg"
        files += path
        return ElementImage(url = "https://storage/$path", origin = ImageOrigin.UPLOAD, storagePath = path)
    }

    override suspend fun copy(image: ElementImage): ElementImage {
        if (failCopies) throw ImageException(ImageError.NETWORK)
        val path = "images/me/${next++}.jpg"
        files += path
        return ElementImage(url = "https://storage/$path", origin = ImageOrigin.COPY, storagePath = path)
    }

    override suspend fun delete(image: ElementImage) {
        if (image.isStored) {
            files -= image.storagePath
            deleted += image.storagePath
        }
    }

    override suspend fun deleteUnused(usedPaths: Set<String>, minAgeMillis: Long) {
        lastUsedPaths = usedPaths
    }
}
