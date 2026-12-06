package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.Flow

class GetDefinitionUseCase(private val repository: DefinitionRepository) {
    operator fun invoke(id: String): Flow<Definition?> = repository.getDefinition(id)
}
