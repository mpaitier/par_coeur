package com.mpaitier.parcoeur.features.image.domain.repositories

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

// Images stored in Firebase Storage, in a folder of the signed-in user.
// The functions throw an ImageException when they fail.
interface ImageRepository {
    // Compresses the picked file and sends it. Returns an image of origin UPLOAD.
    suspend fun upload(uri: String): ElementImage

    // Duplicates a stored image of the library into the folder of the user.
    // Returns an image of origin COPY.
    suspend fun copy(image: ElementImage): ElementImage

    // Deletes the file of a stored image; nothing to do for a link
    suspend fun delete(image: ElementImage)

    // Deletes the files of the user that no element uses any more and that
    // are older than minAgeMillis (an editor may be about to save a new one)
    suspend fun deleteUnused(usedPaths: Set<String>, minAgeMillis: Long)
}
