package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlin.random.Random
import kotlinx.coroutines.flow.first

// Cards of a review: the least known definitions first, in random order within each level
class BuildReviewSessionUseCase(
    private val repository: DefinitionRepository,
    private val random: Random = Random.Default
) {
    suspend operator fun invoke(chapterId: String): List<Definition> = repository.getDefinitions(chapterId)
        .first()
        .shuffled(random)
        .sortedBy { it.level.ordinal } // stable sort: the shuffle is kept inside a level
}
