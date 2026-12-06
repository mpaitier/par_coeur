package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// Manual change of level, from the definition screen
class SetLearningLevelUseCase(private val repository: DefinitionRepository) {
    suspend operator fun invoke(definitionId: String, level: LearningLevel) {
        repository.updateLevel(definitionId, level)
    }
}
