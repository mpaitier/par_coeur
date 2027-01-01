package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.first

// Starts the learning over: first level and empty history. The text of the
// definitions and the flashcards do not change.
class ResetLearningUseCase(private val repository: DefinitionRepository) {
    suspend fun definition(definitionId: String) {
        repository.resetProgress(setOf(definitionId))
    }

    // Every definition of the chapter
    suspend fun chapter(chapterId: String) {
        val ids = repository.getDefinitions(chapterId).first().filter { it.hasProgress }.map { it.id }
        if (ids.isNotEmpty()) repository.resetProgress(ids.toSet())
    }
}
