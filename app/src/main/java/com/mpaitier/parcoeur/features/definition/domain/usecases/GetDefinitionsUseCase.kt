package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Definitions of a chapter in alphabetical order, like a glossary
class GetDefinitionsUseCase(private val repository: DefinitionRepository) {
    private val collator = Collator.getInstance(Locale.FRENCH)

    operator fun invoke(chapterId: String): Flow<List<Definition>> =
        repository.getDefinitions(chapterId).map { definitions ->
            definitions.sortedWith(compareBy(collator) { it.term })
        }
}
