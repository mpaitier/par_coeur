package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository

// A file left in Storage that no element uses is deleted after a day: the
// delay leaves time to an editor, maybe on another device, that has sent a
// file but not yet saved its element
private const val MIN_AGE_MILLIS = 24L * 60 * 60 * 1000

// Deletes the files of the user that no definition or flashcard uses any
// more: those of a deleted chapter, course or year, of an editor closed
// without saving, or whose deletion failed
class CleanUpImagesUseCase(private val imageRepository: ImageRepository) {
    suspend operator fun invoke(usedImages: List<ElementImage>) {
        val usedPaths = usedImages.filter { it.isStored }.mapTo(HashSet()) { it.storagePath }
        imageRepository.deleteUnused(usedPaths, MIN_AGE_MILLIS)
    }
}
