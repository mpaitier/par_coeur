package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository

class AddDefinitionUseCase(private val repository: DefinitionRepository) {
    suspend operator fun invoke(chapterId: String, term: String, content: String): String {
        val trimmedTerm = term.trim()
        val trimmedContent = content.trim()
        require(trimmedTerm.isNotEmpty()) { "Term must not be blank" }
        require(trimmedContent.isNotEmpty()) { "Content must not be blank" }
        return repository.addDefinition(chapterId = chapterId, term = trimmedTerm, content = trimmedContent)
    }
}
