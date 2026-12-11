package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import kotlin.coroutines.cancellation.CancellationException

// Images of an element copied from the library. The stored files are
// duplicated in the folder of the user, so the copy keeps them when the
// author deletes theirs; they do not count in the limit of the user.
// When a file cannot be duplicated, the copy points to the original as a link.
class CopyImagesUseCase(private val imageRepository: ImageRepository) {
    suspend operator fun invoke(images: List<ElementImage>): List<ElementImage> = images.map { image ->
        if (!image.isStored) {
            image
        } else {
            try {
                imageRepository.copy(image)
            } catch (e: CancellationException) {
                throw e
            } catch (ignored: Exception) {
                ElementImage(url = image.url, origin = ImageOrigin.LINK)
            }
        }
    }
}
