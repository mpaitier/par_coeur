package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageUsageRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// First step of saving an element with images: checks the limits, then sends
// the files picked on the device. Returns the images to save on the element.
// If a file fails, the ones already sent are deleted, nothing is saved and
// nothing counts in the week. original is what the element had before, empty
// for a new element: its images are already counted as stored.
class PrepareImagesUseCase(
    private val imageRepository: ImageRepository,
    private val imageUsageRepository: ImageUsageRepository,
    private val observeImageQuota: ObserveImageQuotaUseCase
) {
    suspend operator fun invoke(original: List<ElementImage>, inputs: List<ImageInput>): Result<List<ElementImage>> {
        if (inputs.size > ImageLimits.MAX_PER_ELEMENT) return Result.failure(ImageException(ImageError.TOO_MANY))
        if (inputs.any { it is ImageInput.Device }) {
            val quota = observeImageQuota().first().afterSave(original, inputs)
            if (quota.sentThisWeek > ImageLimits.MAX_SENT_PER_WEEK) {
                return Result.failure(ImageException(ImageError.WEEK_REACHED))
            }
            if (quota.stored > ImageLimits.MAX_STORED) return Result.failure(ImageException(ImageError.STORAGE_FULL))
        }

        val sent = mutableListOf<ElementImage>()
        return try {
            val images = inputs.map { input ->
                when (input) {
                    is ImageInput.Existing -> input.image
                    is ImageInput.Device -> imageRepository.upload(input.uri).also { sent += it }
                }
            }
            if (sent.isNotEmpty()) imageUsageRepository.recordSent(sent.size)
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
