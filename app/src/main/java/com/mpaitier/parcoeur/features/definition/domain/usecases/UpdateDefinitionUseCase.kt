package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

// Changes the term and the content. The learning level is kept.
// images replaces the images (already stored), null keeps them.
class UpdateDefinitionUseCase(private val repository: DefinitionRepository) {
    suspend operator fun invoke(id: String, term: String, content: String, images: List<ElementImage>? = null) {
        val trimmedTerm = term.trim()
        val trimmedContent = content.trim()
        require(trimmedTerm.isNotEmpty()) { "Term must not be blank" }
        require(trimmedContent.isNotEmpty()) { "Content must not be blank" }
        repository.updateDefinition(id = id, term = trimmedTerm, content = trimmedContent, images = images)
    }
}
