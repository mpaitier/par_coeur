package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Number of images the user sent from their device, in all their definitions
// and flashcards. Copies from the library and links do not count.
class ObserveUploadedImageCountUseCase(
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository
) {
    operator fun invoke(): Flow<Int> = combine(
        definitionRepository.getAllDefinitions(),
        flashcardRepository.getAllFlashcards()
    ) { definitions, flashcards ->
        definitions.sumOf { countUploads(it.images) } + flashcards.sumOf { countUploads(it.images) }
    }
}

fun countUploads(images: List<ElementImage>): Int = images.count { it.origin == ImageOrigin.UPLOAD }
