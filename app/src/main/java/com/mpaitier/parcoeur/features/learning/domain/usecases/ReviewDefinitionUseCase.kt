package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository

// Records the answer given during a review and returns the new level
class ReviewDefinitionUseCase(private val repository: DefinitionRepository) {
    suspend operator fun invoke(definition: Definition, known: Boolean) =
        definition.level.afterExercise(passed = known).also { repository.updateLevel(definition.id, it) }
}
