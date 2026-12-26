package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ImageQuota
import com.mpaitier.parcoeur.features.image.domain.entities.countStored
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageUsageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Images sent this week, and images stored in all the definitions and
// flashcards of the user
class ObserveImageQuotaUseCase(
    private val definitionRepository: DefinitionRepository,
    private val flashcardRepository: FlashcardRepository,
    private val imageUsageRepository: ImageUsageRepository
) {
    operator fun invoke(): Flow<ImageQuota> = combine(
        definitionRepository.getAllDefinitions(),
        flashcardRepository.getAllFlashcards(),
        imageUsageRepository.sentThisWeek
    ) { definitions, flashcards, sentThisWeek ->
        ImageQuota(
            sentThisWeek = sentThisWeek,
            stored = definitions.sumOf { countStored(it.images) } + flashcards.sumOf { countStored(it.images) }
        )
    }
}
