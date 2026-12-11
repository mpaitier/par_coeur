package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import kotlin.coroutines.cancellation.CancellationException

// Last step of saving an element: deletes the files of the stored images it
// no longer has. A failure is ignored: the clean-up at the next launch
// deletes the files that no element uses.
class ReleaseImagesUseCase(private val imageRepository: ImageRepository) {
    suspend operator fun invoke(before: List<ElementImage>, after: List<ElementImage>) {
        val keptPaths = after.mapTo(HashSet()) { it.storagePath }
        before.filter { it.isStored && it.storagePath !in keptPaths }.forEach { image ->
            try {
                imageRepository.delete(image)
            } catch (e: CancellationException) {
                throw e
            } catch (ignored: Exception) {
                // Left to the clean-up
            }
        }
    }
}
