package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// First step of saving an element with images: checks the limits, then sends
// the files picked on the device. Returns the images to save on the element.
// If a file fails, the ones already sent are deleted and nothing is saved.
// original is what the element had before, empty for a new element: its
// sent images are already counted in the limit.
class PrepareImagesUseCase(
    private val imageRepository: ImageRepository,
    private val observeUploadedImageCount: ObserveUploadedImageCountUseCase
) {
    suspend operator fun invoke(original: List<ElementImage>, inputs: List<ImageInput>): Result<List<ElementImage>> {
        if (inputs.size > ImageLimits.MAX_PER_ELEMENT) return Result.failure(ImageException(ImageError.TOO_MANY))
        val newFiles = inputs.count { it is ImageInput.Device }
        if (newFiles > 0) {
            val kept = inputs.filterIsInstance<ImageInput.Existing>().map { it.image }
            val removedUploads = countUploads(original) - countUploads(original.filter { it in kept })
            val countAfter = observeUploadedImageCount().first() - removedUploads + newFiles
            if (countAfter > ImageLimits.MAX_UPLOADS_PER_USER) {
                return Result.failure(ImageException(ImageError.QUOTA_REACHED))
            }
        }

        val sent = mutableListOf<ElementImage>()
        return try {
            val images = inputs.map { input ->
                when (input) {
                    is ImageInput.Existing -> input.image
                    is ImageInput.Device -> imageRepository.upload(input.uri).also { sent += it }
                }
            }
            Result.success(images)
        } catch (e: CancellationException) {
            deleteSent(sent)
            throw e
        } catch (e: Exception) {
            deleteSent(sent)
            Result.failure(if (e is ImageException) e else ImageException(ImageError.NETWORK, e))
        }
    }

    // Also runs when the screen is closed during the upload
    private suspend fun deleteSent(sent: List<ElementImage>) = withContext(NonCancellable) {
        sent.forEach { runCatching { imageRepository.delete(it) } }
    }
}
