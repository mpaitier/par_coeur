package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository

// Changes the term and the content. The learning level is kept.
class UpdateDefinitionUseCase(private val repository: DefinitionRepository) {
    suspend operator fun invoke(id: String, term: String, content: String) {
        val trimmedTerm = term.trim()
        val trimmedContent = content.trim()
        require(trimmedTerm.isNotEmpty()) { "Term must not be blank" }
        require(trimmedContent.isNotEmpty()) { "Content must not be blank" }
        repository.updateDefinition(id = id, term = trimmedTerm, content = trimmedContent)
    }
}
