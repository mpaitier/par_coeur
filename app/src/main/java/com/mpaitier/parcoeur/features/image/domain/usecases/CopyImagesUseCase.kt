package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first

// Images of an element copied from the library. The stored files are
// duplicated in the folder of the user, so the copy keeps them when the
// author deletes theirs; they do not count in the limit of the week. When a
// file cannot be duplicated, or once the user has MAX_STORED images, the copy
// points to the original as a link. The images already copied for the previous
// elements are counted only if these elements are saved one after the other.
class CopyImagesUseCase(
    private val imageRepository: ImageRepository,
    private val observeImageQuota: ObserveImageQuotaUseCase
) {
    suspend operator fun invoke(images: List<ElementImage>): List<ElementImage> {
        if (images.none { it.isStored }) return images
        var stored = observeImageQuota().first().stored
        return images.map { image ->
            when {
                !image.isStored -> image
                stored >= ImageLimits.MAX_STORED -> image.asLink()
                else -> duplicate(image).also { if (it.isStored) stored++ }
            }
        }
    }

    private suspend fun duplicate(image: ElementImage): ElementImage = try {
        imageRepository.copy(image)
    } catch (e: CancellationException) {
        throw e
    } catch (ignored: Exception) {
        image.asLink()
    }

    private fun ElementImage.asLink() = ElementImage(url = url, origin = ImageOrigin.LINK)
}
