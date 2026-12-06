package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository

class DeleteDefinitionUseCase(private val repository: DefinitionRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteDefinition(id)
    }
}
