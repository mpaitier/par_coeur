package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// Records the result of an exercise: the level moves up if it was passed,
// and the exercise time is added to the history either way. Returns the new level.
// clock gives the current time in epoch milliseconds; tests replace it.
class ReviewDefinitionUseCase(
    private val repository: DefinitionRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(definition: Definition, known: Boolean): LearningLevel {
        val newLevel = definition.level.afterExercise(passed = known)
        repository.recordExercise(id = definition.id, level = newLevel, practicedAt = clock())
        return newLevel
    }
}
